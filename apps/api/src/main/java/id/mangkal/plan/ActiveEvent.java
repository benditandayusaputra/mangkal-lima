package id.mangkal.plan;

import id.mangkal.geo.Distances;
import id.mangkal.geo.GeoPoint;
import java.time.OffsetDateTime;

record ActiveEvent(
        GeoPoint center, int radiusMeters, OffsetDateTime startsAt, OffsetDateTime endsAt, double multiplier) {

    boolean covers(GeoPoint point, OffsetDateTime at) {
        return !at.isBefore(startsAt) && at.isBefore(endsAt) && Distances.meters(center, point) <= radiusMeters;
    }
}
