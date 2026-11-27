package id.mangkal.vendor;

import id.mangkal.common.Jakarta;
import id.mangkal.common.WorkDays;
import id.mangkal.geo.GeoPoint;
import id.mangkal.planner.VehicleType;
import id.mangkal.scoring.ProductType;
import java.time.LocalTime;
import org.jspecify.annotations.Nullable;

record VendorChanges(
        @Nullable String nickname,
        @Nullable ProductType product,
        @Nullable VehicleType vehicle,
        @Nullable AgeGroup ageGroup,
        @Nullable GeoPoint home,
        @Nullable LocalTime workStart,
        @Nullable LocalTime workEnd,
        @Nullable Integer workDays,
        @Nullable String waPhone,
        boolean isWaPhoneRemoved,
        @Nullable Boolean isSentToCompanion,
        @Nullable Boolean isReminderEnabled,
        @Nullable Boolean isTrialOptIn) {

    static VendorChanges of(VendorUpdateRequest request) {
        return new VendorChanges(
                request.nickname() == null ? null : request.nickname().strip(),
                request.product(),
                request.vehicle(),
                request.ageGroup(),
                request.home(),
                time(request.workStart()),
                time(request.workEnd()),
                request.workDays() == null ? null : WorkDays.toMask(request.workDays()),
                request.waPhone(),
                Boolean.TRUE.equals(request.removeWaPhone()),
                request.sendToCompanion(),
                request.remindersEnabled(),
                request.trialOptIn());
    }

    static VendorChanges of(VendorSettingsUpdate request) {
        return new VendorChanges(
                null,
                request.product(),
                request.vehicle(),
                null,
                request.home(),
                time(request.workStart()),
                time(request.workEnd()),
                request.workDays() == null ? null : WorkDays.toMask(request.workDays()),
                null,
                false,
                null,
                request.remindersEnabled(),
                request.trialOptIn());
    }

    private static @Nullable LocalTime time(@Nullable String clockTime) {
        return clockTime == null ? null : Jakarta.parseClockTime(clockTime);
    }
}
