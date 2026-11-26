package id.mangkal.plan;

import id.mangkal.geo.GeoPoint;
import id.mangkal.planner.VehicleType;
import id.mangkal.scoring.Confidence;
import id.mangkal.scoring.ProductType;
import java.sql.Array;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class PlanRepository {

    private static final String VENDOR_COLUMNS = """
            select id, product, vehicle, ST_Y(home::geometry) as lat, ST_X(home::geometry) as lng, work_start, work_end,
                   work_days, trial_opt_in, reminders_enabled from vendors
            """;
    private static final String PLAN_COLUMNS =
            "select id, vendor_id, plan_date, version, status, model_version, change_reason from daily_plans ";

    private final JdbcClient jdbc;

    PlanRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    Optional<PlanningVendor> vendor(UUID vendorId) {
        return jdbc.sql(VENDOR_COLUMNS + " where id = :id and status = 'ACTIVE'")
                .param("id", vendorId)
                .query(this::toVendor)
                .optional();
    }

    List<PlanningVendor> activeVendors() {
        return jdbc.sql(VENDOR_COLUMNS + " where status = 'ACTIVE' and not is_demo")
                .query(this::toVendor)
                .list();
    }

    Optional<PlanRow> latest(UUID vendorId, LocalDate date) {
        return jdbc.sql(PLAN_COLUMNS + """
                        where vendor_id = :vendor and plan_date = :date
                        order by (status = 'ACTIVE') desc, version desc limit 1
                        """)
                .param("vendor", vendorId)
                .param("date", date)
                .query(this::toPlan)
                .optional();
    }

    Optional<PlanRow> byId(UUID planId) {
        return jdbc.sql(PLAN_COLUMNS + " where id = :id")
                .param("id", planId)
                .query(this::toPlan)
                .optional();
    }

    Optional<PlanRow> active(UUID vendorId, LocalDate date) {
        return latest(vendorId, date).filter(plan -> plan.status() == PlanStatus.ACTIVE);
    }

    boolean exists(UUID vendorId, LocalDate date) {
        return jdbc.sql("select exists (select 1 from daily_plans where vendor_id = :vendor and plan_date = :date)")
                .param("vendor", vendorId)
                .param("date", date)
                .query(Boolean.class)
                .single();
    }

    int nextVersion(UUID vendorId, LocalDate date) {
        return jdbc.sql(
                        "select coalesce(max(version), 0) + 1 from daily_plans where vendor_id = :vendor and plan_date = :date")
                .param("vendor", vendorId)
                .param("date", date)
                .query(Integer.class)
                .single();
    }

    void setStatus(UUID planId, PlanStatus status) {
        jdbc.sql("update daily_plans set status = :status where id = :id")
                .param("id", planId)
                .param("status", status.name())
                .update();
    }

    void insert(PlanRow plan, OffsetDateTime generatedAt) {
        jdbc.sql("""
                insert into daily_plans (id, vendor_id, plan_date, version, status, model_version, change_reason, generated_at)
                values (:id, :vendor, :date, :version, :status, :modelVersion, :reason, :generatedAt)
                """)
                .param("id", plan.id())
                .param("vendor", plan.vendorId())
                .param("date", plan.date())
                .param("version", plan.version())
                .param("status", plan.status().name())
                .param("modelVersion", plan.modelVersion())
                .param("reason", plan.changeReason())
                .param("generatedAt", generatedAt)
                .update();
    }

    List<StopRow> stops(UUID planId) {
        return jdbc.sql("""
                        select s.id, s.route, s.seq, s.stop_point_id, p.label, ST_Y(p.geom::geometry) as lat,
                               ST_X(p.geom::geometry) as lng, s.cell, s.starts_at, s.ends_at, s.reasons, s.confidence,
                               s.is_trial
                        from plan_stops s join stop_points p on p.id = s.stop_point_id
                        where s.plan_id = :plan order by s.route desc, s.seq
                        """).param("plan", planId).query(this::toStop).list();
    }

    private PlanningVendor toVendor(ResultSet rs, int row) throws SQLException {
        return new PlanningVendor(
                rs.getObject("id", UUID.class),
                ProductType.valueOf(rs.getString("product")),
                VehicleType.valueOf(rs.getString("vehicle")),
                new GeoPoint(rs.getDouble("lat"), rs.getDouble("lng")),
                rs.getObject("work_start", LocalTime.class),
                rs.getObject("work_end", LocalTime.class),
                rs.getInt("work_days"),
                rs.getBoolean("trial_opt_in"),
                rs.getBoolean("reminders_enabled"));
    }

    private PlanRow toPlan(ResultSet rs, int row) throws SQLException {
        return new PlanRow(
                rs.getObject("id", UUID.class),
                rs.getObject("vendor_id", UUID.class),
                rs.getObject("plan_date", LocalDate.class),
                rs.getInt("version"),
                PlanStatus.valueOf(rs.getString("status")),
                rs.getString("model_version"),
                rs.getString("change_reason"));
    }

    private StopRow toStop(ResultSet rs, int row) throws SQLException {
        Array reasons = rs.getArray("reasons");
        return new StopRow(
                rs.getObject("id", UUID.class),
                StopRoute.valueOf(rs.getString("route")),
                rs.getInt("seq"),
                rs.getObject("stop_point_id", UUID.class),
                rs.getString("label"),
                new GeoPoint(rs.getDouble("lat"), rs.getDouble("lng")),
                rs.getLong("cell"),
                rs.getObject("starts_at", OffsetDateTime.class),
                rs.getObject("ends_at", OffsetDateTime.class),
                reasons == null ? List.of() : Arrays.asList((String[]) reasons.getArray()),
                Confidence.valueOf(rs.getString("confidence")),
                rs.getBoolean("is_trial"));
    }
}
