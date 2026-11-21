package id.mangkal.admin;

import id.mangkal.geo.ZoneSource;
import id.mangkal.geo.ZoneStatus;
import id.mangkal.geo.ZoneType;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

public record AdminZoneView(
        UUID id,
        ZoneType kind,
        ZoneStatus status,
        String name,
        Map<String, Object> geometry,
        int bufferM,
        OffsetDateTime validFrom,
        @Nullable OffsetDateTime validTo,
        ZoneSource source,
        @Nullable String note) {}
