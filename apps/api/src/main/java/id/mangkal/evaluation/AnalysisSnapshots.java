package id.mangkal.evaluation;

import id.mangkal.common.PageView;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@Repository
class AnalysisSnapshots {

    private static final TypeReference<List<MissedStop>> MISSED = new TypeReference<>() {};

    private final JdbcClient jdbc;
    private final JsonMapper json;

    AnalysisSnapshots(JdbcClient jdbc, JsonMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    AnalysisReportView save(UUID id, AnalysisView view, OffsetDateTime now) {
        jdbc.sql("""
                insert into analysis_reports (id, period_start, period_end, model_version, summary, missed_stops, created_at)
                values (:id, :from, :to, :version, cast(:summary as jsonb), cast(:missed as jsonb), :now)
                on conflict (period_start, period_end, model_version) do update
                set summary = excluded.summary, missed_stops = excluded.missed_stops, created_at = excluded.created_at
                """)
                .param("id", id)
                .param("from", view.from())
                .param("to", view.to())
                .param("version", view.modelVersion())
                .param("summary", json.writeValueAsString(view.summary()))
                .param("missed", json.writeValueAsString(view.missedStops()))
                .param("now", now)
                .update();
        return jdbc.sql("""
                        select id, period_start, period_end, model_version, created_at from analysis_reports
                        where period_start = :from and period_end = :to and model_version = :version
                        """)
                .param("from", view.from())
                .param("to", view.to())
                .param("version", view.modelVersion())
                .query(this::toView)
                .single();
    }

    PageView<AnalysisReportView> page(int limit, int offset) {
        List<AnalysisReportView> items = jdbc.sql("""
                        select id, period_start, period_end, model_version, created_at from analysis_reports
                        order by created_at desc limit :limit offset :offset
                        """)
                .param("limit", limit)
                .param("offset", offset)
                .query(this::toView)
                .list();
        long total = jdbc.sql("select count(*) from analysis_reports")
                .query(Long.class)
                .single();
        return new PageView<>(items, total);
    }

    Optional<List<MissedStop>> missedStops(UUID id) {
        return jdbc.sql("select missed_stops::text from analysis_reports where id = :id")
                .param("id", id)
                .query(String.class)
                .optional()
                .map(text -> json.readValue(text, MISSED));
    }

    private AnalysisReportView toView(ResultSet rs, int row) throws SQLException {
        return new AnalysisReportView(
                rs.getObject("id", UUID.class),
                rs.getObject("period_start", LocalDate.class),
                rs.getObject("period_end", LocalDate.class),
                rs.getString("model_version"),
                rs.getObject("created_at", OffsetDateTime.class));
    }
}
