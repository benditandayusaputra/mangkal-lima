package id.mangkal.plan;

import id.mangkal.geo.GeoPoint;
import id.mangkal.scoring.Confidence;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

record StopRow(
        UUID id,
        StopRoute route,
        int seq,
        UUID stopPointId,
        String label,
        GeoPoint location,
        long cell,
        OffsetDateTime startsAt,
        OffsetDateTime endsAt,
        List<String> reasons,
        Confidence confidence,
        boolean isTrial) {

    StopRow {
        reasons = List.copyOf(reasons);
    }
}
