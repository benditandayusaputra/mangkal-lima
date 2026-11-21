package id.mangkal.admin;

import id.mangkal.geo.GeoPoint;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.OffsetDateTime;

public record EventRequest(
        @NotBlank @Size(max = 120) String name,
        @NotNull @Valid GeoPoint center,
        @Min(50) @Max(3000) int radiusM,
        @NotNull OffsetDateTime startsAt,
        @NotNull OffsetDateTime endsAt,
        @DecimalMin("0") @DecimalMax("3") double demandMultiplier) {}
