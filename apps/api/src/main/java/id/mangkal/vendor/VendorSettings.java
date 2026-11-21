package id.mangkal.vendor;

import id.mangkal.geo.GeoPoint;
import java.time.DayOfWeek;
import java.util.List;

public record VendorSettings(
        String workStart,
        String workEnd,
        List<DayOfWeek> workDays,
        boolean remindersEnabled,
        boolean trialOptIn,
        ProductType product,
        VehicleType vehicle,
        GeoPoint home) {}
