package id.mangkal.admin;

import id.mangkal.geo.GeoPoint;
import id.mangkal.geo.StopPointKind;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

public record StopPointRequest(
        @NotNull StopPointKind kind,
        @NotBlank @Size(max = 120) String label,
        @NotNull @Valid GeoPoint location,
        boolean sheltered,
        @Nullable @Min(1) @Max(100) Integer capacity,
        boolean active) {}
