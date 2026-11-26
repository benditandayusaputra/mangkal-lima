package id.mangkal.vendor;

import id.mangkal.common.Jakarta;
import id.mangkal.common.WorkDays;
import id.mangkal.geo.GeoPoint;
import id.mangkal.planner.VehicleType;
import id.mangkal.scoring.ProductType;
import java.time.DayOfWeek;
import java.util.List;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

public record NewVendor(
        String nickname,
        ProductType product,
        VehicleType vehicle,
        AgeGroup ageGroup,
        GeoPoint home,
        String workStart,
        String workEnd,
        List<DayOfWeek> workDays,
        @Nullable String waPhone,
        Consents consents) {

    public NewVendor {
        workDays = List.copyOf(workDays);
    }

    public static NewVendor of(VendorRegistrationRequest request) {
        return new NewVendor(
                request.nickname().strip(),
                request.product(),
                request.vehicle(),
                request.ageGroup(),
                request.home(),
                request.workStart(),
                request.workEnd(),
                request.workDays(),
                request.waPhone(),
                new Consents(request.consentWhatsapp(), request.consentPilotStudy(), request.sendToCompanion()));
    }

    VendorRecord toRecord(UUID id, UUID userId) {
        return new VendorRecord(
                id,
                userId,
                nickname,
                product,
                vehicle,
                ageGroup,
                home,
                Jakarta.parseClockTime(workStart),
                Jakarta.parseClockTime(workEnd),
                WorkDays.toMask(workDays),
                waPhone,
                consents.isSentToCompanion(),
                true,
                false,
                VendorStatus.ACTIVE);
    }

    public record Consents(boolean isWhatsapp, boolean isPilotStudy, boolean isSentToCompanion) {}
}
