package id.mangkal.plan;

import id.mangkal.geo.GeoPoint;
import id.mangkal.report.ReportValue;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class PlanViewRepository {

    private static final String STOP_TIMES = """
            select s.id, s.plan_id, p.vendor_id, s.seq, sp.label, ST_Y(sp.geom::geometry) as lat,
                   ST_X(sp.geom::geometry) as lng, s.starts_at, s.ends_at
            from plan_stops s join daily_plans p on p.id = s.plan_id
            join stop_points sp on sp.id = s.stop_point_id
            """;

    private final JdbcClient jdbc;

    PlanViewRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    Map<UUID, StopReport> reports(UUID planId) {
        return jdbc
                .sql("""
                        select s.id as stop_id, r.id as report_id, r.value
                        from plan_stops s
                        join daily_plans p on p.id = s.plan_id
                        join daily_plans p2 on p2.vendor_id = p.vendor_id and p2.plan_date = p.plan_date
                        join plan_stops s2 on s2.plan_id = p2.id and s2.stop_point_id = s.stop_point_id
                             and s2.starts_at = s.starts_at
                        join reports r on r.plan_stop_id = s2.id and r.vendor_id = p.vendor_id
                        where s.plan_id = :plan
                        """)
                .param("plan", planId)
                .query((rs, row) -> new StopReport(
                        rs.getObject("stop_id", UUID.class),
                        rs.getObject("report_id", UUID.class),
                        ReportValue.fromScore(rs.getInt("value"))))
                .list()
                .stream()
                .collect(Collectors.toUnmodifiableMap(StopReport::stopId, report -> report, (left, right) -> left));
    }

    boolean hasAudio(UUID planId, OffsetDateTime now) {
        return jdbc.sql("select exists (select 1 from audio_assets where plan_id = :plan and expires_at > :now)")
                .param("plan", planId)
                .param("now", now)
                .query(Boolean.class)
                .single();
    }

    Optional<PlannedStopTime> stop(UUID stopId) {
        return jdbc.sql(STOP_TIMES + " where s.id = :stop")
                .param("stop", stopId)
                .query(this::toTime)
                .optional();
    }

    List<PlannedStopTime> timeline(UUID planId) {
        return jdbc.sql(STOP_TIMES + " where s.plan_id = :plan and s.route = 'MAIN' order by s.seq")
                .param("plan", planId)
                .query(this::toTime)
                .list();
    }

    private PlannedStopTime toTime(ResultSet rs, int row) throws SQLException {
        return new PlannedStopTime(
                rs.getObject("id", UUID.class),
                rs.getObject("plan_id", UUID.class),
                rs.getObject("vendor_id", UUID.class),
                rs.getInt("seq"),
                rs.getString("label"),
                new GeoPoint(rs.getDouble("lat"), rs.getDouble("lng")),
                rs.getObject("starts_at", OffsetDateTime.class),
                rs.getObject("ends_at", OffsetDateTime.class));
    }

    record StopReport(UUID stopId, UUID reportId, ReportValue value) {}
}
