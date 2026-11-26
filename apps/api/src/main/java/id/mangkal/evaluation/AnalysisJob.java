package id.mangkal.evaluation;

import id.mangkal.common.Jakarta;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
class AnalysisJob {

    private static final int DAYS_PER_WEEK = 7;

    private final AnalysisService analysis;
    private final Clock clock;

    AnalysisJob(AnalysisService analysis, Clock clock) {
        this.analysis = analysis;
        this.clock = clock;
    }

    @Scheduled(cron = "0 30 3 * * MON", zone = "Asia/Jakarta")
    void snapshotLastWeek() {
        LocalDate monday = Jakarta.today(clock).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate from = monday.minusDays(DAYS_PER_WEEK);
        analysis.snapshot(new AnalysisRunRequest(from, monday.minusDays(1)));
    }
}
