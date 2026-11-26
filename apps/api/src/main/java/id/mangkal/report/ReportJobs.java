package id.mangkal.report;

import id.mangkal.common.Jakarta;
import java.time.Clock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
class ReportJobs {

    private final QualityService quality;
    private final Clock clock;

    ReportJobs(QualityService quality, Clock clock) {
        this.quality = quality;
        this.clock = clock;
    }

    @Scheduled(cron = "0 30 1 * * *", zone = "Asia/Jakarta")
    void recomputeQuality() {
        quality.recomputeAll();
    }

    @Scheduled(cron = "0 30 23 * * *", zone = "Asia/Jakarta")
    void closeVisits() {
        quality.closeDay(Jakarta.today(clock));
    }
}
