package id.mangkal.evaluation;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record AnalysisReportView(
        UUID id, LocalDate periodStart, LocalDate periodEnd, String modelVersion, OffsetDateTime createdAt) {}
