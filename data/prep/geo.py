import math
from dataclasses import dataclass

import h3
import shapely
from shapely.geometry import mapping

H3_RESOLUTION = 9
METERS_PER_DEGREE_LAT = 110_574.0
METERS_PER_DEGREE_LNG_AT_EQUATOR = 111_320.0


@dataclass(frozen=True)
class LocalProjection:
    origin_lat: float
    origin_lng: float

    def to_meters(self, geometry):
        scale_x = METERS_PER_DEGREE_LNG_AT_EQUATOR * math.cos(math.radians(self.origin_lat))

        def project(coords):
            projected = coords.copy()
            projected[:, 0] = (coords[:, 0] - self.origin_lng) * scale_x
            projected[:, 1] = (coords[:, 1] - self.origin_lat) * METERS_PER_DEGREE_LAT
            return projected

        return shapely.transform(geometry, project)

    def to_lnglat(self, geometry):
        scale_x = METERS_PER_DEGREE_LNG_AT_EQUATOR * math.cos(math.radians(self.origin_lat))

        def unproject(coords):
            restored = coords.copy()
            restored[:, 0] = coords[:, 0] / scale_x + self.origin_lng
            restored[:, 1] = coords[:, 1] / METERS_PER_DEGREE_LAT + self.origin_lat
            return restored

        return shapely.transform(geometry, unproject)


def projection_for(area):
    center = area.centroid
    return LocalProjection(origin_lat=center.y, origin_lng=center.x)


def cells_covering(area):
    return set(h3.geo_to_cells(h3.geo_to_h3shape(mapping(area)), H3_RESOLUTION))


def cell_of(lat, lng):
    return h3.latlng_to_cell(lat, lng, H3_RESOLUTION)


def cell_center(cell):
    lat, lng = h3.cell_to_latlng(cell)
    return shapely.Point(lng, lat)
