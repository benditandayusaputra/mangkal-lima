import argparse
import csv
from collections import defaultdict
from pathlib import Path

import shapely
from shapely.strtree import STRtree

from categories import load_rules
from geo import cell_center, cell_of, cells_covering, projection_for
from osm_source import RawPoi, read_osm
from stops import build_stops, stop_context

DEMAND_RADIUS_METERS = 600.0
DUPLICATE_POI_METERS = 30.0
COORDINATE_DECIMALS = 6
OSM_SOURCE = 'OSM'
STOP_KIND = 'JALAN_LINGKUNGAN'
PREP_DIR = Path(__file__).resolve().parent


def write_csv(path: Path, header: list[str], rows) -> int:
    with path.open('w', encoding='utf-8', newline='') as target:
        writer = csv.writer(target, lineterminator='\n')
        writer.writerow(header)
        count = 0
        for row in rows:
            writer.writerow(row)
            count += 1
    return count


def kelurahan_lookup(kelurahan, service_area):
    inside = [(name, shape) for name, shape in kelurahan if shape.intersects(service_area)]
    tree = STRtree([shape for _, shape in inside])

    def lookup(point: shapely.Point) -> str:
        hits = tree.query(point, predicate='within')
        return inside[hits[0]][0] if len(hits) > 0 else ''

    return lookup


def buffered(area, projection):
    return projection.to_lnglat(projection.to_meters(area).buffer(DEMAND_RADIUS_METERS))


def without_duplicates(pois: list[RawPoi], projection) -> list[RawPoi]:
    kept_by_key: dict[tuple[str, str], list[shapely.Point]] = defaultdict(list)
    kept = []
    for poi in sorted(pois, key=lambda item: item.source_id):
        point = projection.to_meters(poi.point)
        key = (poi.category, poi.name.casefold())
        if poi.name and any(point.distance(other) < DUPLICATE_POI_METERS for other in kept_by_key[key]):
            continue
        kept_by_key[key].append(point)
        kept.append(poi)
    return kept


def rounded(value: float) -> str:
    return f'{value:.{COORDINATE_DECIMALS}f}'


def build(osm_path: Path, out_dir: Path) -> None:
    data = read_osm(osm_path, load_rules(PREP_DIR / 'category_map.csv'))
    projection = projection_for(data.service_area)
    service_cells = cells_covering(data.service_area)
    all_cells = service_cells | cells_covering(buffered(data.service_area, projection))
    lookup = kelurahan_lookup(data.kelurahan, data.service_area)
    pois = without_duplicates(
        [poi for poi in data.pois if cell_of(poi.point.y, poi.point.x) in all_cells], projection
    )
    stops = build_stops(data.stop_roads, stop_context(projection, pois, data.major_roads, service_cells))
    out_dir.mkdir(parents=True, exist_ok=True)
    counts = {
        'cells': write_cells(out_dir, sorted(all_cells), service_cells, lookup),
        'pois': write_pois(out_dir, pois),
        'stop_points': write_stops(out_dir, stops, projection),
    }
    print(', '.join(f'{name}: {count}' for name, count in counts.items()))


def write_cells(out_dir: Path, cells, service_cells, lookup) -> int:
    rows = (
        (cell, lookup(cell_center(cell)) if cell in service_cells else '', str(cell in service_cells).lower())
        for cell in cells
    )
    return write_csv(out_dir / 'cells.csv', ['cell', 'kelurahan', 'in_service_area'], rows)


def write_pois(out_dir: Path, pois: list[RawPoi]) -> int:
    rows = (
        (OSM_SOURCE, poi.source_id, poi.name, poi.category, poi.competes_with, rounded(poi.point.y), rounded(poi.point.x))
        for poi in pois
    )
    header = ['source', 'source_id', 'name', 'category', 'competes_with', 'lat', 'lng']
    return write_csv(out_dir / 'pois.csv', header, rows)


def write_stops(out_dir: Path, stops, projection) -> int:
    def row(stop):
        location = projection.to_lnglat(stop.point)
        return (stop.label, rounded(location.y), rounded(location.x), STOP_KIND, stop.way_id, 'false', '')

    header = ['label', 'lat', 'lng', 'kind', 'osm_way_id', 'sheltered', 'capacity']
    return write_csv(out_dir / 'stop_points.csv', header, (row(stop) for stop in stops))


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description='Build Mangkal seed CSVs from an OSM extract.')
    parser.add_argument('osm', type=Path)
    parser.add_argument('out', type=Path)
    arguments = parser.parse_args()
    build(arguments.osm, arguments.out)
