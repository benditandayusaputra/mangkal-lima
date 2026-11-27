from collections import defaultdict
from dataclasses import dataclass

import shapely
from shapely.strtree import STRtree

from dedupe import SOURCE_PRIORITY
from geo import LocalProjection, cell_of

FIRST_SAMPLE_METERS = 30.0
SAMPLE_SPACING_METERS = 60.0
POI_REACH_METERS = 120.0
MAJOR_ROAD_CLEARANCE_METERS = 15.0
LANDMARK_REACH_METERS = 80.0
FRONT_OF_METERS = 30.0
MIN_STOP_GAP_METERS = 60.0
MAX_STOPS_PER_CELL = 5


@dataclass(frozen=True)
class Landmark:
    name: str
    point: shapely.Point
    priority: int


@dataclass(frozen=True)
class StopContext:
    projection: LocalProjection
    poi_points: STRtree
    landmarks: list[Landmark]
    landmark_points: STRtree
    major_roads: STRtree
    service_cells: frozenset[str]


@dataclass(frozen=True)
class StopCandidate:
    way_id: int
    label: str
    point: shapely.Point
    poi_count: int
    cell: str


def stop_context(projection: LocalProjection, pois, majors, service_cells) -> StopContext:
    poi_points = [projection.to_meters(poi.point) for poi in pois]
    landmarks = [
        Landmark(poi.name, point, SOURCE_PRIORITY[poi.source]) for poi, point in zip(pois, poi_points) if poi.name
    ]
    return StopContext(
        projection=projection,
        poi_points=STRtree(poi_points),
        landmarks=landmarks,
        landmark_points=STRtree([landmark.point for landmark in landmarks]),
        major_roads=STRtree([projection.to_meters(line) for line in majors]),
        service_cells=frozenset(service_cells),
    )


def sample_points(line: shapely.LineString) -> list[shapely.Point]:
    points = []
    distance = min(FIRST_SAMPLE_METERS, line.length / 2)
    while distance <= line.length:
        points.append(line.interpolate(distance))
        distance += SAMPLE_SPACING_METERS
    return points


def describe(point: shapely.Point, context: StopContext, road_name: str) -> str:
    nearby = context.landmark_points.query(point, predicate='dwithin', distance=LANDMARK_REACH_METERS)
    if len(nearby) == 0:
        return road_name
    closest = min(
        (context.landmarks[index] for index in nearby), key=lambda item: (item.priority, item.point.distance(point))
    )
    prefix = 'depan' if closest.point.distance(point) <= FRONT_OF_METERS else 'dekat'
    return f'{prefix} {closest.name}'


def candidate(road, point: shapely.Point, context: StopContext) -> StopCandidate | None:
    if len(context.major_roads.query(point, predicate='dwithin', distance=MAJOR_ROAD_CLEARANCE_METERS)) > 0:
        return None
    poi_count = len(context.poi_points.query(point, predicate='dwithin', distance=POI_REACH_METERS))
    if poi_count == 0:
        return None
    location = context.projection.to_lnglat(point)
    cell = cell_of(location.y, location.x)
    label = describe(point, context, road.name)
    if cell not in context.service_cells or not label:
        return None
    return StopCandidate(road.way_id, label, point, poi_count, cell)


def spread_out(candidates: list[StopCandidate]) -> list[StopCandidate]:
    ranked = sorted(candidates, key=lambda item: (-item.poi_count, item.label, item.point.x, item.point.y))
    chosen: list[StopCandidate] = []
    for item in ranked:
        if len(chosen) == MAX_STOPS_PER_CELL:
            break
        if all(item.point.distance(kept.point) >= MIN_STOP_GAP_METERS for kept in chosen):
            chosen.append(item)
    return chosen


def build_stops(roads, context: StopContext) -> list[StopCandidate]:
    by_cell: dict[str, list[StopCandidate]] = defaultdict(list)
    for road in roads:
        for point in sample_points(context.projection.to_meters(road.line)):
            found = candidate(road, point, context)
            if found is not None:
                by_cell[found.cell].append(found)
    return [stop for cell in sorted(by_cell) for stop in spread_out(by_cell[cell])]
