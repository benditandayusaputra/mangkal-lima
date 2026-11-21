package id.mangkal.admin;

import id.mangkal.geo.GeoPoint;
import java.time.OffsetDateTime;
import java.util.UUID;

public record EventView(
        UUID id,
        String name,
        GeoPoint center,
        int radiusM,
        OffsetDateTime startsAt,
        OffsetDateTime endsAt,
        double demandMultiplier) {}
