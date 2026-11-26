package id.mangkal.evaluation;

import id.mangkal.common.Ids;
import id.mangkal.geo.GeoPoint;
import id.mangkal.scoring.ProductType;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class InterviewRepository {

    private final JdbcClient jdbc;
    private final NamedParameterJdbcTemplate batch;

    InterviewRepository(JdbcClient jdbc, NamedParameterJdbcTemplate batch) {
        this.jdbc = jdbc;
        this.batch = batch;
    }

    void insert(List<InterviewRow> rows, List<Long> cells) {
        SqlParameterSource[] parameters = new SqlParameterSource[rows.size()];
        for (int index = 0; index < rows.size(); index++) {
            parameters[index] = rowOf(rows.get(index), cells.get(index));
        }
        batch.batchUpdate("""
                insert into interview_records (id, interviewed_on, respondent_code, product, vehicle, age_group, spot, cell,
                                               hour_from, hour_to, label, reason)
                values (:id, :on, :code, :product, :vehicle, :ageGroup,
                        ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geography, :cell, :hourFrom, :hourTo, :label, :reason)
                """, parameters);
    }

    private static MapSqlParameterSource rowOf(InterviewRow row, long cell) {
        Map<String, Object> values = new HashMap<>();
        values.put("id", Ids.newId());
        values.put("on", row.interviewedOn());
        values.put("code", row.respondentCode());
        values.put("product", row.product().name());
        values.put("vehicle", row.vehicle());
        values.put("ageGroup", row.ageGroup());
        values.put("lat", row.spot().lat());
        values.put("lng", row.spot().lng());
        values.put("cell", cell);
        values.put("hourFrom", row.hourFrom());
        values.put("hourTo", row.hourTo());
        values.put("label", row.label().name());
        values.put("reason", row.reason());
        return new MapSqlParameterSource(values);
    }

    List<StoredInterview> all() {
        return jdbc.sql("""
                        select i.respondent_code, i.interviewed_on, i.product, i.cell, i.hour_from, i.label,
                               coalesce(c.poi_count, 0) as pois, ST_Y(i.spot::geometry) as lat, ST_X(i.spot::geometry) as lng
                        from interview_records i left join h3_cells c on c.cell = i.cell
                        """)
                .query((rs, row) -> new StoredInterview(
                        rs.getString("respondent_code"),
                        rs.getObject("interviewed_on", LocalDate.class),
                        ProductType.valueOf(rs.getString("product")),
                        rs.getLong("cell"),
                        rs.getInt("hour_from"),
                        InterviewLabel.valueOf(rs.getString("label")),
                        rs.getInt("pois"),
                        new GeoPoint(rs.getDouble("lat"), rs.getDouble("lng"))))
                .list();
    }

    void saveRun(UUID id, String modelVersion, String metricsJson) {
        jdbc.sql("insert into eval_runs (id, model_version, metrics) values (:id, :version, cast(:metrics as jsonb))")
                .param("id", id)
                .param("version", modelVersion)
                .param("metrics", metricsJson)
                .update();
    }

    record StoredInterview(
            String respondentCode,
            LocalDate interviewedOn,
            ProductType product,
            long cell,
            int hourFrom,
            InterviewLabel label,
            int poiCount,
            GeoPoint spot) {}
}
