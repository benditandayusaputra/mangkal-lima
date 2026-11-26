package id.mangkal.report;

import id.mangkal.common.Jakarta;
import id.mangkal.scoring.ProductType;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import org.jspecify.annotations.Nullable;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class HistoryRepository {

    private final JdbcClient jdbc;

    HistoryRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    List<DatedVisit> plannedVisits(UUID vendorId, LocalDate from, LocalDate to) {
        return jdbc.sql("""
                        select p.plan_date, s.id as stop_id, sp.label, s.starts_at, s.ends_at,
                               coalesce(sv.status, 'TIDAK_DIKETAHUI') as status, r.value, r.reason
                        from daily_plans p
                        join plan_stops s on s.plan_id = p.id and s.route = 'MAIN'
                        join stop_points sp on sp.id = s.stop_point_id
                        left join stop_visits sv on sv.plan_stop_id = s.id and sv.vendor_id = p.vendor_id
                        left join reports r on r.plan_stop_id = s.id and r.vendor_id = p.vendor_id
                        where p.vendor_id = :vendor and p.plan_date between :from and :to
                          and p.status in ('ACTIVE', 'SOLD_OUT', 'DAY_OFF')
                        order by p.plan_date desc, s.seq
                        """)
                .param("vendor", vendorId)
                .param("from", from)
                .param("to", to)
                .query(this::toPlanned)
                .list();
    }

    List<DatedVisit> offScheduleVisits(UUID vendorId, LocalDate from, LocalDate to, String label) {
        return jdbc.sql("""
                        select visit_date from stop_visits
                        where vendor_id = :vendor and status = 'DI_LUAR_JADWAL' and visit_date between :from and :to
                        """)
                .param("vendor", vendorId)
                .param("from", from)
                .param("to", to)
                .query((rs, row) -> new DatedVisit(
                        rs.getObject("visit_date", LocalDate.class),
                        new HistoryVisit(null, label, null, null, VisitStatus.DI_LUAR_JADWAL, null, null)))
                .list();
    }

    Map<LocalDate, DayOutcome> outcomes(UUID vendorId, LocalDate from, LocalDate to) {
        return jdbc
                .sql("select day, outcome from day_outcomes where vendor_id = :vendor and day between :from and :to")
                .param("vendor", vendorId)
                .param("from", from)
                .param("to", to)
                .query((rs, row) ->
                        Map.entry(rs.getObject("day", LocalDate.class), DayOutcome.valueOf(rs.getString("outcome"))))
                .list()
                .stream()
                .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    Optional<ProductType> productOf(UUID vendorId) {
        return jdbc.sql("select product from vendors where id = :id")
                .param("id", vendorId)
                .query(String.class)
                .optional()
                .map(ProductType::valueOf);
    }

    void saveOutcome(UUID vendorId, LocalDate day, DayOutcome outcome, ReportSource source) {
        jdbc.sql("""
                insert into day_outcomes (vendor_id, day, outcome, source) values (:vendor, :day, :outcome, :source)
                on conflict (vendor_id, day) do update set outcome = excluded.outcome, source = excluded.source
                """)
                .param("vendor", vendorId)
                .param("day", day)
                .param("outcome", outcome.name())
                .param("source", source.name())
                .update();
    }

    private DatedVisit toPlanned(ResultSet rs, int row) throws SQLException {
        Integer value = rs.getObject("value", Integer.class);
        String reason = rs.getString("reason");
        return new DatedVisit(
                rs.getObject("plan_date", LocalDate.class),
                new HistoryVisit(
                        rs.getObject("stop_id", UUID.class),
                        rs.getString("label"),
                        Jakarta.clockTime(rs.getObject("starts_at", OffsetDateTime.class)),
                        Jakarta.clockTime(rs.getObject("ends_at", OffsetDateTime.class)),
                        VisitStatus.valueOf(rs.getString("status")),
                        value == null ? null : ReportValue.fromScore(value),
                        reasonOf(reason)));
    }

    private static @Nullable ReportReason reasonOf(@Nullable String reason) {
        return reason == null ? null : ReportReason.valueOf(reason);
    }

    record DatedVisit(LocalDate date, HistoryVisit visit) {}
}
