package id.mangkal.auth;

import java.time.OffsetDateTime;
import org.jspecify.annotations.Nullable;

public record PasskeyView(
        String id,
        String label,
        OffsetDateTime createdAt,
        @Nullable OffsetDateTime lastUsedAt) {}
