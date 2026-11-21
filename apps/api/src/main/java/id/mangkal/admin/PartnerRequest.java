package id.mangkal.admin;

import id.mangkal.common.Patterns;
import id.mangkal.geo.GeoPoint;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

public record PartnerRequest(
        @NotBlank @Size(max = 120) String label,
        @NotNull @Valid GeoPoint location,
        boolean sheltered,
        @Nullable @Min(1) @Max(100) Integer capacity,
        @NotBlank @Size(max = 80) String ownerName,
        @Nullable @Size(max = 80) String contact,
        @Nullable @Pattern(regexp = Patterns.CLOCK_TIME) String openFrom,
        @Nullable @Pattern(regexp = Patterns.CLOCK_TIME) String openTo,
        @Nullable @Min(0) @Max(1000000) Integer feePerDay,
        @Nullable @Size(max = 280) String note,
        boolean active) {}
