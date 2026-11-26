package id.mangkal.evaluation;

import id.mangkal.report.ReportReason;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class AnalysisRepository {

    private static final String COUNTED_REPORTS = """
            from reports r
            join plan_stops s on s.id = r.plan_stop_id
            join daily_plans p on p.id = s.plan_id
            left join h3_cells c on c.cell = r.cell
            where p.plan_date between :from and :to and r.counts_for_quality and not r.flagged
              and (cast(:product as text) is null or r.product = cast(:product as text))
              and (cast(:area as text) is null or c.kelurahan ilike cast(:area as text))
            """;

    static final int HIGH_SCORE = 70;

    private final JdbcClient jdbc;

    AnalysisRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    List<CalibrationBucket> calibration(AnalysisFilter filter) {
        return jdbc.sql("""
                        select least(floor(s.score / 10), 9)::int as decile, avg(s.score) as mean_score, count(*) as n,
                               avg(case when r.value = 1 then 1.0 else 0 end) as ramai,
                               avg(case when r.value = -1 then 1.0 else 0 end) as sepi
                        """ + COUNTED_REPORTS + " group by 1 order by 1")
                .paramSource(filter.parameters())
                .query((rs, row) -> new CalibrationBucket(
                        rs.getInt("decile"),
                        rs.getDouble("mean_score"),
                        rs.getInt("n"),
                        rs.getDouble("ramai"),
                        rs.getDouble("sepi")))
                .list();
    }

    List<MissedStop> missedStops(AnalysisFilter filter, OffsetDateTime ignoredSince) {
        return jdbc.sql("""
                        select s.stop_point_id, sp.label, round(avg(s.score))::int as score, count(*) as n,
                               avg(case when r.value = -1 then 1.0 else 0 end) as sepi,
                               mode() within group (order by r.reason) filter (where r.reason is not null) as top_reason
                        """
                        + COUNTED_REPORTS.replace(
                                "join plan_stops s on s.id = r.plan_stop_id",
                                "join plan_stops s on s.id = r.plan_stop_id join stop_points sp on sp.id = s.stop_point_id")
                        + """
                          and not exists (select 1 from analysis_actions a where a.stop_point_id = s.stop_point_id
                                          and a.action = 'ABAIKAN' and a.revoked_at is null and a.created_at >= :ignoredSince)
                        group by s.stop_point_id, sp.label
                        having avg(s.score) >= 70 and count(*) >= 3 and avg(case when r.value = -1 then 1.0 else 0 end) > 0.5
                        order by sepi desc, n desc
                        """)
                .paramSource(filter.parameters().addValue("ignoredSince", ignoredSince))
                .query((rs, row) -> new MissedStop(
                        rs.getObject("stop_point_id", UUID.class),
                        rs.getString("label"),
                        rs.getInt("score"),
                        rs.getInt("n"),
                        rs.getDouble("sepi"),
                        rs.getString("top_reason") == null ? null : ReportReason.valueOf(rs.getString("top_reason"))))
                .list();
    }

    List<ReasonCount> reasons(AnalysisFilter filter) {
        return jdbc.sql("""
                        select r.reason, count(*) as n from reports r
                        join plan_stops s on s.id = r.plan_stop_id join daily_plans p on p.id = s.plan_id
                        left join h3_cells c on c.cell = r.cell
                        where p.plan_date between :from and :to and r.reason is not null
                          and (cast(:product as text) is null or r.product = cast(:product as text))
                          and (cast(:area as text) is null or c.kelurahan ilike cast(:area as text))
                        group by r.reason order by n desc
                        """)
                .paramSource(filter.parameters())
                .query((rs, row) -> new ReasonCount(ReportReason.valueOf(rs.getString("reason")), rs.getInt("n")))
                .list();
    }

    int countedReports(AnalysisFilter filter) {
        return jdbc.sql("select count(*) " + COUNTED_REPORTS)
                .paramSource(filter.parameters())
                .query(Integer.class)
                .single();
    }

    Optional<Double> goodShare(AnalysisFilter filter, boolean isHighScore) {
        String scoreFilter = isHighScore ? " and s.score >= :threshold" : " and s.score < :threshold";
        return jdbc.sql("select avg(case when r.value >= 0 then 1.0 else 0 end) " + COUNTED_REPORTS + scoreFilter)
                .paramSource(filter.parameters().addValue("threshold", HIGH_SCORE))
                .query(Double.class)
                .optional();
    }

    Optional<Double> visitRate(AnalysisFilter filter) {
        return jdbc.sql("""
                        select avg(case when status = 'DIDATANGI' then 1.0 else 0 end) from stop_visits v
                        where v.visit_date between :from and :to and v.status <> 'DI_LUAR_JADWAL'
                          and (cast(:product as text) is null or v.product = cast(:product as text))
                        """)
                .paramSource(filter.parameters())
                .query(Double.class)
                .optional();
    }

    Optional<Double> moreSoldShare(AnalysisFilter filter) {
        return jdbc.sql("""
                        select avg(case when outcome = 'LEBIH_LAKU' then 1.0 else 0 end) from day_outcomes
                        where day between :from and :to
                        """)
                .paramSource(filter.parameters())
                .query(Double.class)
                .optional();
    }
}
