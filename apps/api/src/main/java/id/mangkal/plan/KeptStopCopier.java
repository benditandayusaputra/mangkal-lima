package id.mangkal.plan;

import id.mangkal.common.Ids;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Repository;

@Repository
class KeptStopCopier {

    private final NamedParameterJdbcTemplate jdbc;

    KeptStopCopier(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    void copy(List<UUID> stopIds, UUID toPlanId) {
        SqlParameterSource[] rows = stopIds.stream()
                .map(stopId -> new MapSqlParameterSource(Map.of("id", Ids.newId(), "plan", toPlanId, "source", stopId)))
                .toArray(SqlParameterSource[]::new);
        jdbc.batchUpdate("""
                insert into plan_stops (id, plan_id, route, seq, stop_point_id, cell, starts_at, ends_at, score,
                                        components, reasons, confidence, is_trial)
                select :id, :plan, route, seq, stop_point_id, cell, starts_at, ends_at, score, components, reasons,
                       confidence, is_trial
                from plan_stops where id = :source
                """, rows);
    }
}
