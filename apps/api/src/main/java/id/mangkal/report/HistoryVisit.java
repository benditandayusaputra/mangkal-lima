package id.mangkal.report;

import java.util.UUID;
import org.jspecify.annotations.Nullable;

public record HistoryVisit(
        @Nullable UUID planStopId,
        String label,
        @Nullable String start,
        @Nullable String end,
        VisitStatus status,
        @Nullable ReportValue result,
        @Nullable ReportReason reason) {}
