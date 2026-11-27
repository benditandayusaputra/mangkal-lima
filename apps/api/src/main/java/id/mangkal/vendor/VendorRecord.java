package id.mangkal.vendor;

import id.mangkal.geo.GeoPoint;
import id.mangkal.planner.VehicleType;
import id.mangkal.scoring.ProductType;
import java.time.LocalTime;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

record VendorRecord(
        UUID id,
        @Nullable UUID userId,
        String nickname,
        ProductType product,
        VehicleType vehicle,
        AgeGroup ageGroup,
        GeoPoint home,
        LocalTime workStart,
        LocalTime workEnd,
        int workDays,
        @Nullable String waPhone,
        boolean isSentToCompanion,
        boolean isReminderEnabled,
        boolean isTrialOptIn,
        VendorStatus status) {

    VendorRecord with(VendorChanges changes) {
        return new VendorRecord(
                id,
                userId,
                pick(changes.nickname(), nickname),
                pick(changes.product(), product),
                pick(changes.vehicle(), vehicle),
                pick(changes.ageGroup(), ageGroup),
                pick(changes.home(), home),
                pick(changes.workStart(), workStart),
                pick(changes.workEnd(), workEnd),
                pick(changes.workDays(), workDays),
                changes.isWaPhoneRemoved() ? null : changes.waPhone() == null ? waPhone : changes.waPhone(),
                pick(changes.isSentToCompanion(), isSentToCompanion),
                pick(changes.isReminderEnabled(), isReminderEnabled),
                pick(changes.isTrialOptIn(), isTrialOptIn),
                status);
    }

    private static <T> T pick(@Nullable T change, T current) {
        return change == null ? current : change;
    }
}
