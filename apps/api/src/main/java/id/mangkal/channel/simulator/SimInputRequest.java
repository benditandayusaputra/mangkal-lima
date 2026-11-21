package id.mangkal.channel.simulator;

import id.mangkal.geo.GeoPoint;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

public record SimInputRequest(
        @NotNull SimInputType type,
        @Nullable @Size(max = 500) String payload,
        @Nullable @Valid GeoPoint location) {}
