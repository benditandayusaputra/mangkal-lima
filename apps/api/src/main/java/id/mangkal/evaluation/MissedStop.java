package id.mangkal.evaluation;

import id.mangkal.report.ReportReason;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

public record MissedStop(
        UUID stopPointId,
        String label,
        int score,
        int countedReports,
        double sepiShare,
        @Nullable ReportReason topReason) {}
