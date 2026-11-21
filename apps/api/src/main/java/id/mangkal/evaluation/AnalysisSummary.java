package id.mangkal.evaluation;

import org.jspecify.annotations.Nullable;

public record AnalysisSummary(
        int reportsCounted,
        double visitRate,
        @Nullable Double m13,
        @Nullable Double m14,
        @Nullable Double m15) {}
