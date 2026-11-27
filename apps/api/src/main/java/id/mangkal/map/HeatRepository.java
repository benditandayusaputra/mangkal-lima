package id.mangkal.map;

import id.mangkal.scoring.CategoryContribution;
import id.mangkal.scoring.DayClass;
import id.mangkal.scoring.HourBucket;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@Repository
class HeatRepository {

    private static final TypeReference<List<CategoryContribution>> COMPONENTS = new TypeReference<>() {};

    private final JdbcClient jdbc;
    private final JsonMapper json;

    HeatRepository(JdbcClient jdbc, JsonMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    List<Long> serviceCells() {
        return jdbc.sql("select cell from h3_cells where in_service_area order by cell")
                .query(Long.class)
                .list();
    }

    Map<Long, String> kelurahanNames() {
        return jdbc
                .sql("select cell, kelurahan from h3_cells where in_service_area and kelurahan is not null")
                .query((rs, row) -> Map.entry(rs.getLong("cell"), rs.getString("kelurahan")))
                .list()
                .stream()
                .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    Map<Long, CellScore> baseScores(HeatKey key) {
        return jdbc
                .sql("""
                        select cell, demand, competitors, top_components::text as components from cell_base_score
                        where model_version = :version and product = :product and day_type = :dayType and hour = :hour
                        """)
                .param("version", key.modelVersion())
                .param("product", key.product().name())
                .param("dayType", key.dayType().name())
                .param("hour", key.hour())
                .query((rs, row) -> new CellScore(
                        rs.getLong("cell"),
                        rs.getDouble("demand"),
                        rs.getDouble("competitors"),
                        json.readValue(rs.getString("components"), COMPONENTS)))
                .list()
                .stream()
                .collect(Collectors.toUnmodifiableMap(CellScore::cell, score -> score));
    }

    Map<Long, CellQuality> qualities(HeatKey key) {
        return jdbc
                .sql("""
                        select cell, n, mean_relative from cell_quality
                        where product = :product and hour_bucket = :bucket and day_class = :dayClass
                        """)
                .param("product", key.product().name())
                .param("bucket", HourBucket.of(key.hour()).name())
                .param("dayClass", DayClass.of(key.dayType()).name())
                .query((rs, row) ->
                        Map.entry(rs.getLong("cell"), new CellQuality(rs.getInt("n"), rs.getDouble("mean_relative"))))
                .list()
                .stream()
                .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    Optional<Integer> poiCount(long cell) {
        return jdbc.sql("select poi_count from h3_cells where cell = :cell")
                .param("cell", cell)
                .query(Integer.class)
                .optional();
    }

    List<CompetitorView> competitorsNear(long cell, String product, double radiusMeters) {
        return jdbc.sql("""
                        select p.name, ST_Distance(p.geom, c.center) as distance
                        from pois p join h3_cells c on c.cell = :cell
                        where p.competes_with = :product and ST_DWithin(p.geom, c.center, :radius)
                        order by distance limit 20
                        """)
                .param("cell", cell)
                .param("product", product)
                .param("radius", radiusMeters)
                .query((rs, row) -> new CompetitorView(String.valueOf(rs.getString("name")), rs.getDouble("distance")))
                .list();
    }

    record CompetitorView(String name, double distanceMeters) {}
}
