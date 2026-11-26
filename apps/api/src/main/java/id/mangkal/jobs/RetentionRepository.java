package id.mangkal.jobs;

import java.time.OffsetDateTime;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class RetentionRepository {

    private final JdbcClient jdbc;

    RetentionRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    int deleteMessagesBefore(OffsetDateTime cutoff) {
        return jdbc.sql("delete from messages where created_at < :cutoff")
                .param("cutoff", cutoff)
                .update();
    }

    int anonymizeHistoryBefore(OffsetDateTime cutoff) {
        int reports = jdbc.sql(
                        "update reports set vendor_id = null, note = null where created_at < :cutoff and vendor_id is not null")
                .param("cutoff", cutoff)
                .update();
        int visits = jdbc.sql(
                        "update stop_visits set vendor_id = null where created_at < :cutoff and vendor_id is not null")
                .param("cutoff", cutoff)
                .update();
        int outcomes = jdbc.sql("delete from day_outcomes where created_at < :cutoff")
                .param("cutoff", cutoff)
                .update();
        return reports + visits + outcomes;
    }

    int deleteExpiredLoginLinks(OffsetDateTime now) {
        return jdbc.sql("delete from login_links where expires_at < :now")
                .param("now", now)
                .update();
    }

    int deleteFinishedJobsBefore(OffsetDateTime cutoff) {
        return jdbc.sql(
                        "delete from outbox_jobs where status in ('DONE', 'CANCELLED', 'FAILED') and created_at < :cutoff")
                .param("cutoff", cutoff)
                .update();
    }
}
