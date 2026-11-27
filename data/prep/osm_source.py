from dataclasses import dataclass, field
from pathlib import Path

import osmium
import shapely

from categories import CategoryRule, match

OSM = 'OSM'
SERVICE_AREA_NAME = 'Jakarta Selatan'
SERVICE_AREA_LEVEL = '5'
KELURAHAN_LEVEL = '7'
STOP_ROAD_TYPES = frozenset({'residential', 'living_street', 'unclassified', 'service'})
EXCLUDED_SERVICE_TYPES = frozenset({'parking_aisle', 'parking', 'drive-through'})
MAJOR_ROAD_TYPES = frozenset({
    'motorway', 'motorway_link', 'trunk', 'trunk_link', 'primary', 'primary_link', 'secondary', 'secondary_link'
})


@dataclass(frozen=True)
class RawPoi:
    source: str
    source_id: str
    name: str
    category: str
    competes_with: str
    point: shapely.Point


@dataclass(frozen=True)
class Road:
    way_id: int
    name: str
    line: shapely.LineString


@dataclass
class OsmData:
    service_area: shapely.Geometry | None = None
    kelurahan: list[tuple[str, shapely.Geometry]] = field(default_factory=list)
    pois: list[RawPoi] = field(default_factory=list)
    stop_roads: list[Road] = field(default_factory=list)
    major_roads: list[shapely.LineString] = field(default_factory=list)


def clean_name(tags) -> str:
    return ' '.join(tags.get('name', '').split())


def is_stop_road(tags) -> bool:
    if tags.get('highway') not in STOP_ROAD_TYPES or tags.get('area') == 'yes':
        return False
    return tags.get('service') not in EXCLUDED_SERVICE_TYPES


class OsmCollector:
    def __init__(self, rules: list[CategoryRule]):
        self.rules = rules
        self.factory = osmium.geom.WKBFactory()
        self.data = OsmData()

    def geometry(self, create, entity):
        try:
            return shapely.from_wkb(bytes.fromhex(create(entity)))
        except (osmium.InvalidLocationError, RuntimeError):
            return None

    def add_poi(self, source_id: str, tags, point) -> None:
        found = match(self.rules, tags)
        if found is None or point is None:
            return
        self.data.pois.append(RawPoi(OSM, source_id, clean_name(tags), found.category, found.competes_with, point))

    def node(self, node) -> None:
        if len(node.tags) == 0:
            return
        self.add_poi(f'node/{node.id}', node.tags, self.geometry(self.factory.create_point, node))

    def way(self, way) -> None:
        tags = way.tags
        if tags.get('highway') in MAJOR_ROAD_TYPES:
            line = self.geometry(self.factory.create_linestring, way)
            if line is not None:
                self.data.major_roads.append(line)
        elif is_stop_road(tags):
            line = self.geometry(self.factory.create_linestring, way)
            if line is not None:
                self.data.stop_roads.append(Road(way.id, clean_name(tags), line))

    def area(self, area) -> None:
        tags = area.tags
        if tags.get('boundary') == 'administrative':
            self.boundary(area)
            return
        if match(self.rules, tags) is None:
            return
        shape = self.geometry(self.factory.create_multipolygon, area)
        kind = 'way' if area.from_way() else 'relation'
        self.add_poi(f'{kind}/{area.orig_id()}', tags, None if shape is None else shape.representative_point())

    def boundary(self, area) -> None:
        level = area.tags.get('admin_level')
        if level not in (SERVICE_AREA_LEVEL, KELURAHAN_LEVEL):
            return
        shape = self.geometry(self.factory.create_multipolygon, area)
        if shape is None:
            return
        if level == SERVICE_AREA_LEVEL and clean_name(area.tags) == SERVICE_AREA_NAME:
            self.data.service_area = shape
        elif level == KELURAHAN_LEVEL:
            self.data.kelurahan.append((clean_name(area.tags), shape))


def read_osm(path: Path, rules: list[CategoryRule]) -> OsmData:
    collector = OsmCollector(rules)
    handlers = {'n': collector.node, 'w': collector.way, 'a': collector.area}
    for entity in osmium.FileProcessor(str(path)).with_locations().with_areas():
        handler = handlers.get(entity.type_str())
        if handler is not None:
            handler(entity)
    if collector.data.service_area is None:
        raise SystemExit(f'Service area {SERVICE_AREA_NAME} not found in {path}')
    return collector.data
