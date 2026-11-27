import unittest

import shapely

from dedupe import without_duplicates
from geo import LocalProjection
from osm_source import RawPoi

ORIGIN = LocalProjection(origin_lat=-6.2297, origin_lng=106.8532)


def poi(source: str, name: str, x: float, category: str = 'SEKOLAH') -> RawPoi:
    return RawPoi(source, f'{source}/{name}/{x}', name, category, '', ORIGIN.to_lnglat(shapely.Point(x, 0)))


class DedupeTest(unittest.TestCase):
    def kept(self, pois):
        return [(item.source, item.name) for item in without_duplicates(pois, ORIGIN)]

    def test_osm_wins_over_overture_and_foursquare_for_the_same_place(self):
        pois = [poi('FSQ', 'SDN Tebet Barat 01', 5), poi('OVERTURE', 'SD Negeri Tebet Barat 01', 10), poi('OSM', 'SDN Tebet Barat 01', 0)]
        self.assertEqual(self.kept(pois), [('OSM', 'SDN Tebet Barat 01')])

    def test_far_apart_or_different_places_are_kept(self):
        pois = [
            poi('OSM', 'SDN Tebet Barat 01', 0),
            poi('OVERTURE', 'SDN Tebet Barat 01', 80),
            poi('OVERTURE', 'Masjid Al Ikhlas', 5),
            poi('FSQ', 'SDN Tebet Barat 01', 5, category='KANTOR'),
        ]
        self.assertEqual(len(self.kept(pois)), 4)

    def test_unnamed_places_are_never_merged(self):
        self.assertEqual(len(self.kept([poi('OSM', '', 0), poi('OSM', '', 1)])), 2)


if __name__ == '__main__':
    unittest.main()
