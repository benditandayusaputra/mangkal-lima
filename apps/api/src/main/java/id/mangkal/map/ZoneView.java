package id.mangkal.map;

import id.mangkal.geo.ZoneType;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

public record ZoneView(
        UUID id,
        ZoneType kind,
        String name,
        Map<String, Object> geometry,
        OffsetDateTime validFrom,
        @Nullable OffsetDateTime validTo) {}
