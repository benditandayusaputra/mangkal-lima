package id.mangkal.plan;

import id.mangkal.geo.GeoPoint;
import java.time.OffsetDateTime;
import java.util.UUID;

public record PlannedStopTime(
        UUID stopId,
        UUID planId,
        UUID vendorId,
        int seq,
        String label,
        GeoPoint location,
        OffsetDateTime startsAt,
        OffsetDateTime endsAt) {}
