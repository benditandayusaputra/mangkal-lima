package id.mangkal.admin;

import id.mangkal.geo.ZoneType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.OffsetDateTime;
import java.util.Map;
import org.jspecify.annotations.Nullable;

public record ZoneRequest(
        @NotNull ZoneType kind,
        @NotBlank @Size(max = 120) String name,
        @NotEmpty Map<String, Object> geometry,
        @Min(0) @Max(500) int bufferM,
        @Nullable OffsetDateTime validFrom,
        @Nullable OffsetDateTime validTo,
        @Nullable @Size(max = 280) String note) {}
