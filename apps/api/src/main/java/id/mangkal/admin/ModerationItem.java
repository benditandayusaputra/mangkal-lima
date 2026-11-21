package id.mangkal.admin;

import id.mangkal.geo.GeoPoint;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

public record ModerationItem(
        UUID id,
        ModerationKind kind,
        String summary,
        @Nullable GeoPoint location,
        OffsetDateTime createdAt) {}
