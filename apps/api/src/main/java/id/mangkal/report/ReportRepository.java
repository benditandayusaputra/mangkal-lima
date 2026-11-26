package id.mangkal.report;

import id.mangkal.scoring.DayType;
import id.mangkal.scoring.ProductType;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class ReportRepository {

    private static final String REPORT_COLUMNS =
            "select r.id, r.vendor_id, r.plan_stop_id, r.cell, r.product, r.hour, r.day_type, r.value, r.reason, "
                    + "r.created_at from reports r ";

    private final JdbcClient jdbc;

    ReportRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    Optional<ReportStop> stopOf(UUID stopId) {
        return jdbc.sql("""
                        select s.id, p.vendor_id, s.stop_point_id, p.plan_date, s.cell, s.starts_at, s.ends_at, v.product,
                               v.baseline_report
                        from plan_stops s join daily_plans p on p.id = s.plan_id join vendors v on v.id = p.vendor_id
                        where s.id = :stop and s.route = 'MAIN'
                        """)
                .param("stop", stopId)
                .query((rs, row) -> new ReportStop(
                        rs.getObject("id", UUID.class),
                        rs.getObject("vendor_id", UUID.class),
                        rs.getObject("stop_point_id", UUID.class),
                        rs.getObject("plan_date", LocalDate.class),
                        rs.getLong("cell"),
                        rs.getObject("starts_at", OffsetDateTime.class),
                        rs.getObject("ends_at", OffsetDateTime.class),
                        ProductType.valueOf(rs.getString("product")),
                        rs.getDouble("baseline_report")))
                .optional();
    }

    Optional<StoredReport> existingFor(ReportStop stop) {
        return jdbc.sql(REPORT_COLUMNS + """
                        join plan_stops s on s.id = r.plan_stop_id join daily_plans p on p.id = s.plan_id
                        where r.vendor_id = :vendor and p.plan_date = :date and s.stop_point_id = :stopPoint
                          and s.starts_at = :startsAt
                        """)
                .param("vendor", stop.vendorId())
                .param("date", stop.date())
                .param("stopPoint", stop.stopPointId())
                .param("startsAt", stop.startsAt())
                .query(this::toReport)
                .optional();
    }

    Optional<StoredReport> byId(UUID reportId, UUID vendorId) {
        return jdbc.sql(REPORT_COLUMNS + " where r.id = :id and r.vendor_id = :vendor")
                .param("id", reportId)
                .param("vendor", vendorId)
                .query(this::toReport)
                .optional();
    }

    int recentInCell(UUID vendorId, long cell, OffsetDateTime since) {
        return jdbc.sql(
                        "select count(*) from reports where vendor_id = :vendor and cell = :cell and created_at >= :since")
                .param("vendor", vendorId)
                .param("cell", cell)
                .param("since", since)
                .query(Integer.class)
                .single();
    }

    int countByVendor(UUID vendorId) {
        return jdbc.sql("select count(*) from reports where vendor_id = :vendor")
                .param("vendor", vendorId)
                .query(Integer.class)
                .single();
    }

    CellStats cellStats(long cell, ProductType product) {
        return jdbc.sql("""
                        select count(*) as n,
                               coalesce(percentile_cont(0.5) within group (order by relative_value), 0) as median
                        from reports where cell = :cell and product = :product and counts_for_quality and not flagged
                        """)
                .param("cell", cell)
                .param("product", product.name())
                .query((rs, row) -> new CellStats(rs.getInt("n"), rs.getDouble("median")))
                .single();
    }

    void insert(NewReport report) {
        StoredReport stored = report.report();
        jdbc.sql("""
                insert into reports (id, vendor_id, plan_stop_id, cell, product, hour, day_type, value, relative_value,
                                     weight, source, flagged, created_at)
                values (:id, :vendor, :stop, :cell, :product, :hour, :dayType, :value, :relative, :weight, :source,
                        :flagged, :createdAt)
                on conflict (vendor_id, plan_stop_id) do nothing
                """)
                .param("id", stored.id())
                .param("vendor", stored.vendorId())
                .param("stop", stored.planStopId())
                .param("cell", stored.cell())
                .param("product", stored.product().name())
                .param("hour", stored.hour())
                .param("dayType", stored.dayType().name())
                .param("value", stored.value().score())
                .param("relative", report.relativeValue())
                .param("weight", report.weight())
                .param("source", report.source().name())
                .param("flagged", report.isFlagged())
                .param("createdAt", stored.createdAt())
                .update();
    }

    boolean isHoliday(LocalDate date) {
        return jdbc.sql("select exists (select 1 from holidays where day = :day and kind = 'LIBUR')")
                .param("day", date)
                .query(Boolean.class)
                .single();
    }

    void updateBaseline(UUID vendorId, double baseline) {
        jdbc.sql("update vendors set baseline_report = :baseline where id = :id")
                .param("id", vendorId)
                .param("baseline", baseline)
                .update();
    }

    int setReason(UUID reportId, ReportReason reason, @Nullable String note, OffsetDateTime at) {
        return jdbc.sql("""
                        update reports set reason = :reason, note = :note, reason_at = :at,
                            counts_for_quality = :counts
                        where id = :id and reason is null
                        """)
                .param("id", reportId)
                .param("reason", reason.name())
                .param("note", note)
                .param("at", at)
                .param("counts", ReasonRules.countsForQuality(reason))
                .update();
    }

    private StoredReport toReport(ResultSet rs, int row) throws SQLException {
        String reason = rs.getString("reason");
        return new StoredReport(
                rs.getObject("id", UUID.class),
                rs.getObject("vendor_id", UUID.class),
                rs.getObject("plan_stop_id", UUID.class),
                rs.getLong("cell"),
                ProductType.valueOf(rs.getString("product")),
                rs.getInt("hour"),
                DayType.valueOf(rs.getString("day_type")),
                ReportValue.fromScore(rs.getInt("value")),
                reason == null ? null : ReportReason.valueOf(reason),
                rs.getObject("created_at", OffsetDateTime.class));
    }

    record CellStats(int reports, double median) {}
}
