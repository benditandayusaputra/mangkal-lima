package id.mangkal.evaluation;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record AnalysisRunRequest(
        @NotNull LocalDate from, @NotNull LocalDate to) {}
