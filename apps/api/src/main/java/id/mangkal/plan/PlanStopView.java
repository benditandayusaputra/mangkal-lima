package id.mangkal.plan;

import id.mangkal.report.ReportValue;
import id.mangkal.scoring.Confidence;
import java.util.List;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

public record PlanStopView(
        UUID id,
        int seq,
        StopRoute route,
        String label,
        String place,
        List<String> whereabouts,
        double lat,
        double lng,
        String start,
        String end,
        List<String> reasons,
        Confidence confidence,
        boolean isTrial,
        @Nullable ReportValue reported,
        @Nullable UUID reportId,
        String mapsUrl) {}
