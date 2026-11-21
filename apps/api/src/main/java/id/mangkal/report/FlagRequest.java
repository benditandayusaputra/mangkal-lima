package id.mangkal.report;

import id.mangkal.geo.GeoPoint;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record FlagRequest(
        @NotNull FlagKind kind, @NotNull @Valid GeoPoint location) {}
