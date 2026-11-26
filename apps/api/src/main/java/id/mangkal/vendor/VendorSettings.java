package id.mangkal.vendor;

import id.mangkal.geo.GeoPoint;
import id.mangkal.planner.VehicleType;
import id.mangkal.scoring.ProductType;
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
