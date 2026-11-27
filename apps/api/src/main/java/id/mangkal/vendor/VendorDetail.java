package id.mangkal.vendor;

import id.mangkal.geo.GeoPoint;
import id.mangkal.planner.VehicleType;
import id.mangkal.scoring.ProductType;
import java.time.DayOfWeek;
import java.util.List;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

public record VendorDetail(
        UUID id,
        String nickname,
        ProductType product,
        VehicleType vehicle,
        AgeGroup ageGroup,
        GeoPoint home,
        String workStart,
        String workEnd,
        List<DayOfWeek> workDays,
        @Nullable String waPhone,
        boolean consentWhatsapp,
        boolean sendToCompanion,
        boolean remindersEnabled,
        boolean trialOptIn,
        VendorStatus status,
        boolean hasPasskey) {}
