package id.mangkal.admin;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class MetricsRepository {

    private final JdbcClient jdbc;

    MetricsRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    int activeVendors() {
        return jdbc.sql("select count(*) from vendors where status = 'ACTIVE' and not is_demo")
                .query(Integer.class)
                .single();
    }

    int reportsSince(OffsetDateTime since) {
        return count("select count(*) from reports where created_at >= :since", since);
    }

    int messagesSentSince(OffsetDateTime since) {
        return count(
                "select count(*) from messages where direction = 'OUT' and status <> 'FAILED' and created_at >= :since",
                since);
    }

    Optional<Double> latestMetric(String name) {
        return jdbc.sql("""
                        select (metrics ->> :name)::float8 from eval_runs
                        where metrics ->> :name is not null order by created_at desc limit 1
                        """).param("name", name).query(Double.class).optional();
    }

    Optional<OffsetDateTime> lastPlanGenerated(LocalDate date) {
        return jdbc.sql("select max(generated_at) from daily_plans where plan_date = :date")
                .param("date", date)
                .query(OffsetDateTime.class)
                .optional();
    }

    Optional<OffsetDateTime> lastWeatherFetch() {
        return jdbc.sql("select max(fetched_at) from weather_hourly")
                .query(OffsetDateTime.class)
                .optional();
    }

    boolean hasBaseScores(String version) {
        return jdbc.sql("select exists (select 1 from cell_base_score where model_version = :version)")
                .param("version", version)
                .query(Boolean.class)
                .single();
    }

    int outbox(String status) {
        return jdbc.sql("select count(*) from outbox_jobs where status = :status")
                .param("status", status)
                .query(Integer.class)
                .single();
    }

    private int count(String sql, OffsetDateTime since) {
        return jdbc.sql(sql).param("since", since).query(Integer.class).single();
    }
}
