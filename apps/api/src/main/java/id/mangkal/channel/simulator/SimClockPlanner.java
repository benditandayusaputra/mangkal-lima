package id.mangkal.channel.simulator;

import id.mangkal.common.Jakarta;
import id.mangkal.plan.PlannedStopTime;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;

final class SimClockPlanner {

    private static final LocalTime MORNING = LocalTime.of(5, 0);
    private static final long REMINDER_LEAD_MINUTES = 15;
    private static final long DAY_SUMMARY_DELAY_MINUTES = 30;

    private SimClockPlanner() {}

    static OffsetDateTime next(SimClockTarget target, OffsetDateTime now, LocalDate date, List<PlannedStopTime> stops) {
        return switch (target) {
            case MORNING -> latest(now, Jakarta.at(date, MORNING));
            case NEXT_MOVE ->
                stops.stream()
                        .filter(stop -> stop.seq() > 1)
                        .map(stop -> stop.startsAt().minusMinutes(REMINDER_LEAD_MINUTES))
                        .filter(now::isBefore)
                        .min(Comparator.naturalOrder())
                        .orElseGet(() -> next(SimClockTarget.STOP_END, now, date, stops));
            case STOP_END ->
                stops.stream()
                        .map(PlannedStopTime::endsAt)
                        .filter(now::isBefore)
                        .min(Comparator.naturalOrder())
                        .orElseGet(() -> dayEnd(now, stops));
        };
    }

    static boolean isDayFinished(OffsetDateTime now, List<PlannedStopTime> stops) {
        return stops.stream()
                .map(PlannedStopTime::endsAt)
                .max(Comparator.naturalOrder())
                .map(end -> !now.isBefore(end.plusMinutes(DAY_SUMMARY_DELAY_MINUTES)))
                .orElse(true);
    }

    private static OffsetDateTime dayEnd(OffsetDateTime now, List<PlannedStopTime> stops) {
        return stops.stream()
                .map(PlannedStopTime::endsAt)
                .max(Comparator.naturalOrder())
                .map(end -> end.plusMinutes(DAY_SUMMARY_DELAY_MINUTES))
                .orElse(now);
    }

    private static OffsetDateTime latest(OffsetDateTime first, OffsetDateTime second) {
        return first.isAfter(second) ? first : second;
    }
}
