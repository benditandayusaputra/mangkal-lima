package id.mangkal.vendor;

import id.mangkal.common.Jakarta;
import id.mangkal.common.WorkDays;

final class VendorViews {

    private VendorViews() {}

    static VendorDetail detail(VendorRecord vendor, boolean hasPasskey, boolean consentWhatsapp) {
        return new VendorDetail(
                vendor.id(),
                vendor.nickname(),
                vendor.product(),
                vendor.vehicle(),
                vendor.ageGroup(),
                vendor.home(),
                Jakarta.clockTime(vendor.workStart()),
                Jakarta.clockTime(vendor.workEnd()),
                WorkDays.fromMask(vendor.workDays()),
                vendor.waPhone(),
                consentWhatsapp,
                vendor.isSentToCompanion(),
                vendor.isReminderEnabled(),
                vendor.isTrialOptIn(),
                vendor.status(),
                hasPasskey);
    }

    static VendorSettings settings(VendorRecord vendor) {
        return new VendorSettings(
                Jakarta.clockTime(vendor.workStart()),
                Jakarta.clockTime(vendor.workEnd()),
                WorkDays.fromMask(vendor.workDays()),
                vendor.isReminderEnabled(),
                vendor.isTrialOptIn(),
                vendor.product(),
                vendor.vehicle(),
                vendor.home());
    }
}
