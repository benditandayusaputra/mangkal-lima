package id.mangkal.evaluation;

import java.time.LocalDate;
import java.util.List;

public record AnalysisView(
        LocalDate from,
        LocalDate to,
        String modelVersion,
        AnalysisSummary summary,
        List<CalibrationBucket> calibration,
        List<MissedStop> missedStops,
        List<ReasonCount> reasons) {}
