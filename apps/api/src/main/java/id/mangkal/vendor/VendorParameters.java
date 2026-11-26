package id.mangkal.vendor;

import java.util.HashMap;
import java.util.Map;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;

final class VendorParameters {

    private VendorParameters() {}

    static MapSqlParameterSource of(VendorRecord vendor, long homeCell) {
        Map<String, Object> values = new HashMap<>();
        values.put("id", vendor.id());
        values.put("user", vendor.userId());
        values.put("nickname", vendor.nickname());
        values.put("product", vendor.product().name());
        values.put("vehicle", vendor.vehicle().name());
        values.put("ageGroup", vendor.ageGroup().name());
        values.put("lat", vendor.home().lat());
        values.put("lng", vendor.home().lng());
        values.put("homeCell", homeCell);
        values.put("workStart", vendor.workStart());
        values.put("workEnd", vendor.workEnd());
        values.put("workDays", vendor.workDays());
        values.put("phone", vendor.waPhone());
        values.put("sendToCompanion", vendor.isSentToCompanion());
        values.put("reminders", vendor.isReminderEnabled());
        values.put("trial", vendor.isTrialOptIn());
        return new MapSqlParameterSource(values);
    }
}
