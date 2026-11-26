package id.mangkal.jobs;

import id.mangkal.common.Ids;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@Repository
class OutboxRepository {

    private static final TypeReference<Map<String, String>> PAYLOAD = new TypeReference<>() {};
    private static final String RETURNING = " returning id, kind, payload::text as payload, run_at, attempts";

    private final JdbcClient jdbc;
    private final JsonMapper json;

    OutboxRepository(JdbcClient jdbc, JsonMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    void insert(NewOutboxJob job) {
        jdbc.sql("""
                insert into outbox_jobs (id, kind, payload, run_at, status, dedupe_key)
                values (:id, :kind, cast(:payload as jsonb), :runAt, 'PENDING', :dedupeKey)
                on conflict (dedupe_key) do nothing
                """)
                .param("id", Ids.newId())
                .param("kind", job.kind().name())
                .param("payload", json.writeValueAsString(job.payload()))
                .param("runAt", job.runAt())
                .param("dedupeKey", job.dedupeKey())
                .update();
    }

    List<OutboxJob> claimDue(OffsetDateTime now, OffsetDateTime lockedUntil, int limit) {
        return jdbc.sql("""
                        update outbox_jobs set status = 'RUNNING', locked_until = :lockedUntil, attempts = attempts + 1
                        where id in (
                            select id from outbox_jobs
                            where status = 'PENDING' and run_at <= :now and payload ->> 'simSessionId' is null
                            order by run_at limit :limit for update skip locked)
                        """ + RETURNING)
                .param("now", now)
                .param("lockedUntil", lockedUntil)
                .param("limit", limit)
                .query(this::toJob)
                .list();
    }

    List<OutboxJob> claimSimulated(String simSessionId, OffsetDateTime until) {
        return jdbc.sql("""
                        update outbox_jobs set status = 'RUNNING', attempts = attempts + 1
                        where id in (
                            select id from outbox_jobs
                            where status = 'PENDING' and run_at <= :until and payload ->> 'simSessionId' = :session
                            order by run_at for update skip locked)
                        """ + RETURNING)
                .param("until", until)
                .param("session", simSessionId)
                .query(this::toJob)
                .list();
    }

    void finish(UUID id, OutboxOutcome outcome) {
        jdbc.sql("update outbox_jobs set status = 'DONE', locked_until = null, last_error = :note where id = :id")
                .param("id", id)
                .param("note", outcome == OutboxOutcome.SKIPPED ? "SKIPPED" : null)
                .update();
    }

    void retryOrFail(UUID id, @Nullable OffsetDateTime retryAt, String error) {
        jdbc.sql("""
                update outbox_jobs
                set status = case when cast(:retryAt as timestamptz) is null then 'FAILED' else 'PENDING' end,
                    run_at = coalesce(cast(:retryAt as timestamptz), run_at), locked_until = null, last_error = :error
                where id = :id
                """)
                .param("id", id)
                .param("retryAt", retryAt)
                .param("error", error)
                .update();
    }

    void releaseExpiredLocks(OffsetDateTime now) {
        jdbc.sql(
                        "update outbox_jobs set status = 'PENDING', locked_until = null where status = 'RUNNING' and locked_until < :now")
                .param("now", now)
                .update();
    }

    int cancelPending(String payloadKey, String payloadValue) {
        return jdbc.sql("""
                        update outbox_jobs set status = 'CANCELLED'
                        where status = 'PENDING' and payload ->> :key = :value
                        """)
                .param("key", payloadKey)
                .param("value", payloadValue)
                .update();
    }

    private OutboxJob toJob(ResultSet rs, int row) throws SQLException {
        return new OutboxJob(
                rs.getObject("id", UUID.class),
                OutboxKind.valueOf(rs.getString("kind")),
                json.readValue(rs.getString("payload"), PAYLOAD),
                rs.getObject("run_at", OffsetDateTime.class),
                rs.getInt("attempts"));
    }
}
