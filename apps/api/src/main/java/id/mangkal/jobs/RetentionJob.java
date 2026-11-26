package id.mangkal.jobs;

import id.mangkal.common.Jakarta;
import java.time.Clock;
import java.time.Duration;
import java.time.OffsetDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
class RetentionJob {

    private static final Logger LOG = LoggerFactory.getLogger(RetentionJob.class);
    private static final Duration MESSAGES = Duration.ofDays(90);
    private static final Duration PERSONAL_HISTORY = Duration.ofDays(365);
    private static final Duration FINISHED_JOBS = Duration.ofDays(30);

    private final RetentionRepository retention;
    private final Clock clock;

    RetentionJob(RetentionRepository retention, Clock clock) {
        this.retention = retention;
        this.clock = clock;
    }

    @Scheduled(cron = "0 0 3 * * *", zone = "Asia/Jakarta")
    void purge() {
        OffsetDateTime now = Jakarta.now(clock);
        int messages = retention.deleteMessagesBefore(now.minus(MESSAGES));
        int anonymized = retention.anonymizeHistoryBefore(now.minus(PERSONAL_HISTORY));
        int links = retention.deleteExpiredLoginLinks(now);
        int jobs = retention.deleteFinishedJobsBefore(now.minus(FINISHED_JOBS));
        LOG.info(
                "Retention: {} messages, {} history rows anonymized, {} login links, {} outbox jobs",
                messages,
                anonymized,
                links,
                jobs);
    }
}
