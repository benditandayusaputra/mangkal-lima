package id.mangkal.plan;

import id.mangkal.geo.GeoPoint;
import id.mangkal.planner.VehicleType;
import id.mangkal.scoring.ProductType;
import java.time.LocalTime;
import java.util.UUID;

record PlanningVendor(
        UUID id,
        ProductType product,
        VehicleType vehicle,
        GeoPoint home,
        LocalTime workStart,
        LocalTime workEnd,
        int workDays,
        boolean isTrialOptIn,
        boolean isReminderEnabled) {}
