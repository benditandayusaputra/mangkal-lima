package id.mangkal.data;

import id.mangkal.geo.GeoPoint;
import id.mangkal.scoring.NearbyPoi;
import java.util.List;

record ScoredCell(long cell, GeoPoint center, List<NearbyPoi> pois) {

    ScoredCell {
        pois = List.copyOf(pois);
    }
}
