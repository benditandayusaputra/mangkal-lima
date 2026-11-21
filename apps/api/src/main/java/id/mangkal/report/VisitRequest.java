package id.mangkal.report;

import id.mangkal.geo.GeoPoint;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record VisitRequest(@NotNull @Valid GeoPoint location) {}
