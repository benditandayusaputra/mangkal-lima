package id.mangkal.report;

import java.time.OffsetDateTime;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

public record ReportView(
        UUID id,
        UUID planStopId,
        ReportValue value,
        @Nullable ReportReason reason,
        OffsetDateTime createdAt) {}
