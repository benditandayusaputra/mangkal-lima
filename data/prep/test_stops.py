import unittest

import shapely

from geo import LocalProjection, cell_of
from osm_source import RawPoi, Road
from stops import MAX_STOPS_PER_CELL, build_stops, stop_context

ORIGIN = LocalProjection(origin_lat=-6.2297, origin_lng=106.8532)


def lnglat(x: float, y: float) -> shapely.Point:
    return ORIGIN.to_lnglat(shapely.Point(x, y))


def poi(name: str, x: float, y: float, source: str = 'OSM') -> RawPoi:
    return RawPoi(source, f'{source}/{name}', name, 'SEKOLAH', '', lnglat(x, y))


def road(way_id: int, name: str, start: tuple[float, float], end: tuple[float, float]) -> Road:
    return Road(way_id, name, ORIGIN.to_lnglat(shapely.LineString([start, end])))


def service_cells() -> set[str]:
    return {cell_of(point.y, point.x) for point in (lnglat(x, y) for x in range(-400, 401, 20) for y in range(-400, 401, 20))}


class StopRulesTest(unittest.TestCase):
    def build(self, roads, pois, majors=()):
        context = stop_context(ORIGIN, pois, [ORIGIN.to_lnglat(line) for line in majors], service_cells())
        return build_stops(roads, context)

    def test_stops_need_a_poi_nearby(self):
        stops = self.build([road(1, 'Gang Mawar', (0, 0), (200, 0))], [poi('SD Tebet 01', 500, 500)])
        self.assertEqual(stops, [])

    def test_label_uses_the_nearest_named_landmark(self):
        stops = self.build([road(1, 'Gang Mawar', (0, 0), (60, 0))], [poi('SD Tebet 01', 30, 10)])
        self.assertEqual([stop.label for stop in stops], ['depan SD Tebet 01'])

    def test_osm_landmark_is_preferred_over_a_closer_overture_one(self):
        pois = [poi('Warung Baung', 30, 2, 'OVERTURE'), poi('Masjid Al Ikhlas', 30, 60)]
        stops = self.build([road(1, 'Gang Mawar', (0, 0), (60, 0))], pois)
        self.assertEqual([stop.label for stop in stops], ['dekat Masjid Al Ikhlas'])

    def test_far_landmark_falls_back_to_the_road_name(self):
        stops = self.build([road(1, 'Gang Mawar', (0, 0), (60, 0))], [poi('SD Tebet 01', 30, 100)])
        self.assertEqual([stop.label for stop in stops], ['Gang Mawar'])

    def test_points_beside_a_major_road_are_skipped(self):
        major = shapely.LineString([(0, 5), (200, 5)])
        stops = self.build([road(1, 'Gang Mawar', (0, 0), (200, 0))], [poi('SD Tebet 01', 100, 20)], [major])
        self.assertEqual(stops, [])

    def test_each_cell_keeps_at_most_five_spread_out_stops(self):
        roads = [road(index, f'Gang {index}', (-300, index * 70.0), (300, index * 70.0)) for index in range(-3, 4)]
        stops = self.build(roads, [poi('Masjid Al Ikhlas', 0, 0)])
        per_cell = {}
        for stop in stops:
            per_cell.setdefault(stop.cell, []).append(stop)
        self.assertTrue(stops)
        for kept in per_cell.values():
            self.assertLessEqual(len(kept), MAX_STOPS_PER_CELL)
            gaps = [a.point.distance(b.point) for a in kept for b in kept if a is not b]
            self.assertTrue(all(gap >= 60 for gap in gaps))


if __name__ == '__main__':
    unittest.main()
