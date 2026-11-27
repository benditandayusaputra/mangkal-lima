package id.mangkal.admin;

import id.mangkal.geo.GeoPoint;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

public record PartnerView(
        UUID stopPointId,
        String label,
        GeoPoint location,
        boolean sheltered,
        @Nullable Integer capacity,
        String ownerName,
        @Nullable String contact,
        @Nullable String openFrom,
        @Nullable String openTo,
        @Nullable Integer feePerDay,
        @Nullable String note,
        boolean active) {}
