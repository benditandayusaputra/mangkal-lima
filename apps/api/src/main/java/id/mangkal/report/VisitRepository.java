package id.mangkal.report;

import id.mangkal.common.Ids;
import id.mangkal.scoring.ProductType;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class VisitRepository {

    private final JdbcClient jdbc;
    private final NamedParameterJdbcTemplate batch;

    VisitRepository(JdbcClient jdbc, NamedParameterJdbcTemplate batch) {
        this.jdbc = jdbc;
        this.batch = batch;
    }

    void upsertPlanned(ReportStop stop, VisitStatus status, VisitEvidence evidence, @Nullable UUID reportId) {
        jdbc.sql("""
                insert into stop_visits (id, vendor_id, plan_stop_id, visit_date, cell, product, status, evidence, report_id)
                values (:id, :vendor, :stop, :date, :cell, :product, :status, :evidence, :report)
                on conflict (vendor_id, plan_stop_id) where plan_stop_id is not null do update
                set status = excluded.status, evidence = excluded.evidence,
                    report_id = coalesce(excluded.report_id, stop_visits.report_id), updated_at = now()
                """)
                .param("id", Ids.newId())
                .param("vendor", stop.vendorId())
                .param("stop", stop.stopId())
                .param("date", stop.date())
                .param("cell", stop.cell())
                .param("product", stop.product().name())
                .param("status", status.name())
                .param("evidence", evidence.name())
                .param("report", reportId)
                .update();
    }

    UUID insertOffSchedule(UUID vendorId, LocalDate date, long cell, ProductType product) {
        UUID id = Ids.newId();
        jdbc.sql("""
                insert into stop_visits (id, vendor_id, visit_date, cell, product, status, evidence)
                values (:id, :vendor, :date, :cell, :product, 'DI_LUAR_JADWAL', 'LOKASI')
                """)
                .param("id", id)
                .param("vendor", vendorId)
                .param("date", date)
                .param("cell", cell)
                .param("product", product.name())
                .update();
        return id;
    }

    int closeDay(LocalDate date) {
        SqlParameterSource[] rows = jdbc.sql("""
                        select p.vendor_id, s.id as stop_id, s.cell, v.product
                        from plan_stops s join daily_plans p on p.id = s.plan_id join vendors v on v.id = p.vendor_id
                        where p.plan_date = :date and p.status = 'ACTIVE' and s.route = 'MAIN'
                          and not exists (select 1 from stop_visits sv where sv.vendor_id = p.vendor_id
                                          and sv.plan_stop_id = s.id)
                        """)
                .param("date", date)
                .query((rs, row) -> new MapSqlParameterSource(Map.of(
                        "id", Ids.newId(),
                        "vendor", rs.getObject("vendor_id", UUID.class),
                        "stop", rs.getObject("stop_id", UUID.class),
                        "date", date,
                        "cell", rs.getLong("cell"),
                        "product", rs.getString("product"))))
                .list()
                .toArray(SqlParameterSource[]::new);
        batch.batchUpdate("""
                insert into stop_visits (id, vendor_id, plan_stop_id, visit_date, cell, product, status, evidence)
                values (:id, :vendor, :stop, :date, :cell, :product, 'TIDAK_DIKETAHUI', 'TANPA_KABAR')
                on conflict do nothing
                """, rows);
        return rows.length;
    }
}
