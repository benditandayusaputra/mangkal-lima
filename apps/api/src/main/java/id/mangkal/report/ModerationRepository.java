package id.mangkal.report;

import id.mangkal.report.ModerationService.FlaggedReport;
import id.mangkal.scoring.DayType;
import id.mangkal.scoring.ProductType;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class ModerationRepository {

    private final JdbcClient jdbc;

    ModerationRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    List<FlaggedReport> flagged(int limit, int offset) {
        return jdbc.sql("""
                        select r.id, r.product, r.value, r.hour, ST_Y(c.center::geometry) as lat,
                               ST_X(c.center::geometry) as lng, r.created_at
                        from reports r left join h3_cells c on c.cell = r.cell
                        where r.flagged order by r.created_at desc limit :limit offset :offset
                        """)
                .param("limit", limit)
                .param("offset", offset)
                .query((rs, row) -> new FlaggedReport(
                        rs.getObject("id", UUID.class),
                        ReportValue.fromScore(rs.getInt("value")) + " " + rs.getString("product") + " jam "
                                + rs.getInt("hour"),
                        rs.getDouble("lat"),
                        rs.getDouble("lng"),
                        rs.getObject("created_at", OffsetDateTime.class)))
                .list();
    }

    long countFlagged() {
        return jdbc.sql("select count(*) from reports where flagged")
                .query(Long.class)
                .single();
    }

    Optional<QualityKey> resolveFlag(UUID reportId, boolean isApproved) {
        return jdbc.sql("""
                        update reports set flagged = false, weight = case when :approved then 1 else 0 end,
                            counts_for_quality = case when :approved then counts_for_quality else false end
                        where id = :id and flagged
                        returning cell, product, hour, day_type
                        """)
                .param("id", reportId)
                .param("approved", isApproved)
                .query((rs, row) -> QualityKey.of(
                        rs.getLong("cell"),
                        ProductType.valueOf(rs.getString("product")),
                        rs.getInt("hour"),
                        DayType.valueOf(rs.getString("day_type"))))
                .optional();
    }
}
