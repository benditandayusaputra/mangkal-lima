package id.mangkal.data;

import id.mangkal.common.CsvRow;
import id.mangkal.geo.GeoPoint;
import id.mangkal.geo.H3Grid;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SeedService {

    private final SeedWriter writer;
    private final JdbcClient jdbc;
    private final H3Grid grid;

    SeedService(SeedWriter writer, JdbcClient jdbc, H3Grid grid) {
        this.writer = writer;
        this.jdbc = jdbc;
        this.grid = grid;
    }

    @Transactional(readOnly = true)
    public boolean isLoaded(String dataVersion) {
        return jdbc.sql("select exists (select 1 from seed_loads where data_version = :version)")
                .param("version", dataVersion)
                .query(Boolean.class)
                .single();
    }

    @Transactional
    public int loadCells(Path file) {
        return writer.write(file, SeedSql.CELLS, row -> {
            long cell = grid.fromHex(row.required("cell"));
            GeoPoint center = grid.centerOf(cell);
            Map<String, Object> values = new HashMap<>();
            values.put("cell", cell);
            values.put("boundary", grid.boundaryWkt(cell));
            values.put("lat", center.lat());
            values.put("lng", center.lng());
            values.put("kelurahan", row.optional("kelurahan").orElse(null));
            values.put(
                    "inServiceArea",
                    !"false".equalsIgnoreCase(row.optional("in_service_area").orElse("true")));
            return values;
        });
    }

    @Transactional
    public int loadPois(Path file) {
        if (!Files.isRegularFile(file)) {
            return 0;
        }
        jdbc.sql(SeedSql.CLEAR_SEEDED_POIS).update();
        int loaded = writer.write(file, SeedSql.POIS, row -> {
            Map<String, Object> values = located(row);
            values.put("id", stableId("poi", row.required("source") + ":" + row.required("source_id")));
            values.put("source", row.required("source"));
            values.put("sourceId", row.required("source_id"));
            values.put("name", row.optional("name").orElse(null));
            values.put("category", row.required("category"));
            values.put("competesWith", row.optional("competes_with").orElse(null));
            return values;
        });
        jdbc.sql(SeedSql.POI_COUNTS).update();
        return loaded;
    }

    @Transactional
    public int loadStopPoints(Path file) {
        if (!Files.isRegularFile(file)) {
            return 0;
        }
        jdbc.sql(SeedSql.RETIRE_SEEDED_STOPS).update();
        return writer.write(file, SeedSql.STOP_POINTS, row -> {
            Map<String, Object> values = located(row);
            values.put("id", stableId("stop", row.required("lat") + "," + row.required("lng")));
            values.put("kind", row.optional("kind").orElse("JALAN_LINGKUNGAN"));
            values.put("label", row.required("label"));
            values.put(
                    "osmWayId", row.optional("osm_way_id").map(Long::parseLong).orElse(null));
            values.put(
                    "sheltered", Boolean.parseBoolean(row.optional("sheltered").orElse("false")));
            values.put(
                    "capacity", row.optional("capacity").map(Short::parseShort).orElse(null));
            return values;
        });
    }

    @Transactional
    public int loadHolidays(Path file) {
        return writer.write(
                file,
                SeedSql.HOLIDAYS,
                row -> Map.of(
                        "day", LocalDate.parse(row.required("day")),
                        "name", row.required("name"),
                        "kind", row.optional("kind").orElse("LIBUR")));
    }

    @Transactional
    public void markLoaded(String dataVersion) {
        jdbc.sql("insert into seed_loads (data_version) values (:version) on conflict do nothing")
                .param("version", dataVersion)
                .update();
    }

    private Map<String, Object> located(CsvRow row) {
        GeoPoint point = new GeoPoint(row.number("lat"), row.number("lng"));
        Map<String, Object> values = new HashMap<>();
        values.put("lat", point.lat());
        values.put("lng", point.lng());
        values.put("cell", grid.cellOf(point));
        return values;
    }

    private static UUID stableId(String kind, String key) {
        return UUID.nameUUIDFromBytes((kind + ":" + key).getBytes(StandardCharsets.UTF_8));
    }
}
