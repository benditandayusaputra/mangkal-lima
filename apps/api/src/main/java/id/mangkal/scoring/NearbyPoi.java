package id.mangkal.scoring;

import org.jspecify.annotations.Nullable;

public record NearbyPoi(
        PoiCategory category,
        double distanceMeters,
        @Nullable ProductType competesWith) {}
