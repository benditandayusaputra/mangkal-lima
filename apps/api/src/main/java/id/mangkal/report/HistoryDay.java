package id.mangkal.report;

import java.time.LocalDate;
import java.util.List;
import org.jspecify.annotations.Nullable;

public record HistoryDay(LocalDate date, @Nullable DayOutcome outcome, List<HistoryVisit> visits) {}
