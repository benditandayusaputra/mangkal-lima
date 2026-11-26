package id.mangkal.report;

import id.mangkal.scoring.DayClass;
import id.mangkal.scoring.DayType;
import id.mangkal.scoring.HourBucket;
import id.mangkal.scoring.ProductType;
import id.mangkal.scoring.TimeProfiles;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class QualityRepository {

    private final JdbcClient jdbc;
    private final NamedParameterJdbcTemplate batch;

    QualityRepository(JdbcClient jdbc, NamedParameterJdbcTemplate batch) {
        this.jdbc = jdbc;
        this.batch = batch;
    }

    void recompute(QualityKey key, OffsetDateTime now) {
        jdbc.sql("""
                insert into cell_quality (cell, product, hour_bucket, day_class, n, mean_relative, updated_at)
                select :cell, :product, :bucket, :dayClass, count(*),
                       coalesce(sum(relative_value * weight) / nullif(sum(weight), 0), 0), :now
                from reports
                where cell = :cell and product = :product and counts_for_quality and not flagged and weight > 0
                  and hour in (:hours) and day_type in (:dayTypes)
                on conflict (cell, product, hour_bucket, day_class) do update
                set n = excluded.n, mean_relative = excluded.mean_relative, updated_at = excluded.updated_at
                """)
                .param("cell", key.cell())
                .param("product", key.product().name())
                .param("bucket", key.bucket().name())
                .param("dayClass", key.dayClass().name())
                .param("hours", hoursOf(key.bucket()))
                .param("dayTypes", dayTypesOf(key.dayClass()))
                .param("now", now)
                .update();
    }

    List<QualityKey> reportedKeys() {
        return jdbc
                .sql("select distinct cell, product, hour, day_type from reports")
                .query((rs, row) -> QualityKey.of(
                        rs.getLong("cell"),
                        ProductType.valueOf(rs.getString("product")),
                        rs.getInt("hour"),
                        DayType.valueOf(rs.getString("day_type"))))
                .list()
                .stream()
                .distinct()
                .toList();
    }

    List<CompetitionKey> competitionReports(OffsetDateTime since) {
        return jdbc.sql("""
                        select cell, product, hour from reports
                        where reason = 'BANYAK_SAINGAN' and created_at >= :since
                        """)
                .param("since", since)
                .query((rs, row) -> new CompetitionKey(
                        rs.getLong("cell"),
                        ProductType.valueOf(rs.getString("product")),
                        HourBucket.of(rs.getInt("hour"))))
                .list();
    }

    void replaceCompetitionFeedback(Map<CompetitionKey, Long> counts, OffsetDateTime now) {
        jdbc.sql("delete from competition_feedback").update();
        SqlParameterSource[] rows = counts.entrySet().stream()
                .map(entry -> new MapSqlParameterSource(Map.of(
                        "cell", entry.getKey().cell(),
                        "product", entry.getKey().product().name(),
                        "bucket", entry.getKey().bucket().name(),
                        "n", entry.getValue(),
                        "now", now)))
                .toArray(SqlParameterSource[]::new);
        batch.batchUpdate("""
                insert into competition_feedback (cell, product, hour_bucket, n, updated_at)
                values (:cell, :product, :bucket, :n, :now)
                """, rows);
    }

    private static List<Integer> hoursOf(HourBucket bucket) {
        return IntStream.range(0, TimeProfiles.HOURS_PER_DAY)
                .filter(hour -> HourBucket.of(hour) == bucket)
                .boxed()
                .toList();
    }

    private static List<String> dayTypesOf(DayClass dayClass) {
        return Arrays.stream(DayType.values())
                .filter(dayType -> DayClass.of(dayType) == dayClass)
                .map(Enum::name)
                .toList();
    }
}
