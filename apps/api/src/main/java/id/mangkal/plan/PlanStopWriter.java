package id.mangkal.plan;

import id.mangkal.common.Ids;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.json.JsonMapper;

@Repository
class PlanStopWriter {

    private final NamedParameterJdbcTemplate jdbc;
    private final JsonMapper json;

    PlanStopWriter(NamedParameterJdbcTemplate jdbc, JsonMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    List<UUID> insert(UUID planId, List<ComposedStop> stops, int keptMainStops) {
        List<UUID> ids = stops.stream().map(stop -> Ids.newId()).toList();
        SqlParameterSource[] rows = new SqlParameterSource[stops.size()];
        int mainSeq = keptMainStops;
        int backupSeq = 0;
        for (int index = 0; index < stops.size(); index++) {
            ComposedStop stop = stops.get(index);
            int seq = stop.route() == StopRoute.MAIN ? ++mainSeq : ++backupSeq;
            rows[index] = rowOf(planId, ids.get(index), stop, seq);
        }
        jdbc.batchUpdate("""
                insert into plan_stops (id, plan_id, route, seq, stop_point_id, cell, starts_at, ends_at, score, components,
                                        reasons, confidence, is_trial)
                values (:id, :plan, :route, :seq, :stopPoint, :cell, :startsAt, :endsAt, :score, cast(:components as jsonb),
                        :reasons, :confidence, :trial)
                """, rows);
        return ids;
    }

    private MapSqlParameterSource rowOf(UUID planId, UUID id, ComposedStop stop, int seq) {
        return new MapSqlParameterSource(Map.ofEntries(
                Map.entry("id", id),
                Map.entry("plan", planId),
                Map.entry("route", stop.route().name()),
                Map.entry("seq", seq),
                Map.entry("stopPoint", stop.stopPointId()),
                Map.entry("cell", stop.cell()),
                Map.entry("startsAt", stop.startsAt()),
                Map.entry("endsAt", stop.endsAt()),
                Map.entry("score", stop.score()),
                Map.entry("components", json.writeValueAsString(stop.components())),
                Map.entry("reasons", stop.reasons().toArray(String[]::new)),
                Map.entry("confidence", stop.confidence().name()),
                Map.entry("trial", stop.isTrial())));
    }
}
