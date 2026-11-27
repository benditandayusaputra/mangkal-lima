from collections import defaultdict
from difflib import SequenceMatcher

import shapely

from geo import LocalProjection
from osm_source import RawPoi

DUPLICATE_POI_METERS = 30.0
NAME_SIMILARITY = 0.8
SOURCE_PRIORITY = {'OSM': 0, 'OVERTURE': 1, 'FSQ': 2}
NEIGHBOR_OFFSETS = tuple((dx, dy) for dx in (-1, 0, 1) for dy in (-1, 0, 1))


def normalized(name: str) -> str:
    return ''.join(character for character in name.casefold() if character.isalnum())


def similar(first: str, second: str) -> bool:
    return first == second or SequenceMatcher(None, first, second).ratio() >= NAME_SIMILARITY


def bucket_of(point: shapely.Point) -> tuple[int, int]:
    return int(point.x // DUPLICATE_POI_METERS), int(point.y // DUPLICATE_POI_METERS)


class KeptPois:
    def __init__(self):
        self.buckets: dict[tuple[str, int, int], list[tuple[shapely.Point, str]]] = defaultdict(list)

    def has_twin(self, category: str, point: shapely.Point, name: str) -> bool:
        column, row = bucket_of(point)
        for dx, dy in NEIGHBOR_OFFSETS:
            for other, other_name in self.buckets.get((category, column + dx, row + dy), ()):
                if point.distance(other) < DUPLICATE_POI_METERS and similar(name, other_name):
                    return True
        return False

    def add(self, category: str, point: shapely.Point, name: str) -> None:
        column, row = bucket_of(point)
        self.buckets[(category, column, row)].append((point, name))


def without_duplicates(pois: list[RawPoi], projection: LocalProjection) -> list[RawPoi]:
    kept_pois = KeptPois()
    kept = []
    for poi in sorted(pois, key=lambda item: (SOURCE_PRIORITY[item.source], item.source_id)):
        point = projection.to_meters(poi.point)
        name = normalized(poi.name)
        if name and kept_pois.has_twin(poi.category, point, name):
            continue
        kept_pois.add(poi.category, point, name)
        kept.append(poi)
    return kept
