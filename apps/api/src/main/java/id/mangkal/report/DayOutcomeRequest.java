package id.mangkal.report;

import jakarta.validation.constraints.NotNull;

public record DayOutcomeRequest(@NotNull DayOutcome outcome) {}
