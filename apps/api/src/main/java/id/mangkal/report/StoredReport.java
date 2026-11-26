package id.mangkal.report;

import id.mangkal.scoring.DayType;
import id.mangkal.scoring.ProductType;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

record StoredReport(
        UUID id,
        UUID vendorId,
        UUID planStopId,
        long cell,
        ProductType product,
        int hour,
        DayType dayType,
        ReportValue value,
        @Nullable ReportReason reason,
        OffsetDateTime createdAt) {

    ReportView toView() {
        return new ReportView(id, planStopId, value, reason, createdAt);
    }
}
