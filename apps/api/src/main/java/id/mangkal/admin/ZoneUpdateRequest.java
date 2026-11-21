package id.mangkal.admin;

import id.mangkal.geo.ZoneStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.time.OffsetDateTime;
import org.jspecify.annotations.Nullable;

public record ZoneUpdateRequest(
        @Nullable @Size(min = 1, max = 120) String name,
        @Nullable ZoneStatus status,
        @Nullable @Min(0) @Max(500) Integer bufferM,
        @Nullable OffsetDateTime validFrom,
        @Nullable OffsetDateTime validTo,
        @Nullable @Size(max = 280) String note) {}
