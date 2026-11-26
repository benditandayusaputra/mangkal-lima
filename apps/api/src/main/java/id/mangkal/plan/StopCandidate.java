package id.mangkal.plan;

import id.mangkal.geo.GeoPoint;
import java.util.UUID;

record StopCandidate(
        UUID stopPointId,
        String label,
        GeoPoint location,
        long cell,
        boolean isSheltered,
        boolean isPartner,
        int poiCount,
        double distanceToCenter) {}
