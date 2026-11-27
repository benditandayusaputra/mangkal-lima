package id.mangkal.data;

import id.mangkal.geo.GeoPoint;
import id.mangkal.scoring.PoiCategory;
import id.mangkal.scoring.ProductType;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.json.JsonMapper;

@Repository
class BaseScoreRepository {

    private static final Set<String> CATEGORIES =
            Arrays.stream(PoiCategory.values()).map(Enum::name).collect(Collectors.toUnmodifiableSet());
    private static final Set<String> PRODUCTS =
            Arrays.stream(ProductType.values()).map(Enum::name).collect(Collectors.toUnmodifiableSet());

    private final JdbcClient jdbc;
    private final NamedParameterJdbcTemplate batch;
    private final JsonMapper json;

    BaseScoreRepository(JdbcClient jdbc, NamedParameterJdbcTemplate batch, JsonMapper json) {
        this.jdbc = jdbc;
        this.batch = batch;
        this.json = json;
    }

    List<CellCenter> serviceCells() {
        return jdbc.sql("""
                        select cell, ST_Y(center::geometry) as lat, ST_X(center::geometry) as lng
                        from h3_cells where in_service_area
                        """)
                .query((rs, row) ->
                        new CellCenter(rs.getLong("cell"), new GeoPoint(rs.getDouble("lat"), rs.getDouble("lng"))))
                .list();
    }

    List<PoiPoint> pois() {
        return jdbc
                .sql("""
                        select cell, category, competes_with, ST_Y(geom::geometry) as lat, ST_X(geom::geometry) as lng
                        from pois
                        """)
                .query((rs, row) -> toPoi(
                        rs.getLong("cell"),
                        rs.getString("category"),
                        rs.getString("competes_with"),
                        new GeoPoint(rs.getDouble("lat"), rs.getDouble("lng"))))
                .list()
                .stream()
                .flatMap(Optional::stream)
                .toList();
    }

    void prepareLongStatement() {
        jdbc.sql("set local statement_timeout = '120s'").update();
    }

    void deleteScores(String version) {
        jdbc.sql("delete from cell_base_score where model_version = :version")
                .param("version", version)
                .update();
    }

    void deleteOtherVersions(String version) {
        jdbc.sql("delete from cell_base_score where model_version <> :version")
                .param("version", version)
                .update();
    }

    void insert(String version, List<BaseScoreRow> rows) {
        SqlParameterSource[] parameters = rows.stream()
                .map(row -> new MapSqlParameterSource(Map.of(
                        "version", version,
                        "product", row.key().product().name(),
                        "dayType", row.key().dayType().name(),
                        "hour", row.key().hour(),
                        "cell", row.cell(),
                        "demand", row.score().demand(),
                        "competitors", row.score().competitors(),
                        "components", json.writeValueAsString(row.score().topComponents()))))
                .toArray(SqlParameterSource[]::new);
        batch.batchUpdate("""
                insert into cell_base_score
                    (model_version, product, day_type, hour, cell, demand, competitors, top_components)
                values (:version, :product, :dayType, :hour, :cell, :demand, :competitors, cast(:components as jsonb))
                """, parameters);
    }

    private static Optional<PoiPoint> toPoi(long cell, String category, String competesWith, GeoPoint location) {
        if (!CATEGORIES.contains(category)) {
            return Optional.empty();
        }
        ProductType competitor =
                competesWith != null && PRODUCTS.contains(competesWith) ? ProductType.valueOf(competesWith) : null;
        return Optional.of(new PoiPoint(cell, PoiCategory.valueOf(category), competitor, location));
    }

    record CellCenter(long cell, GeoPoint center) {}
}
