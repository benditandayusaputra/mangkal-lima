package id.mangkal.admin;

import id.mangkal.geo.GeoPoint;
import id.mangkal.geo.StopPointKind;
import id.mangkal.geo.StopPointSource;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

public record StopPointView(
        UUID id,
        StopPointKind kind,
        String label,
        GeoPoint location,
        boolean sheltered,
        @Nullable Integer capacity,
        StopPointSource source,
        boolean active) {}
