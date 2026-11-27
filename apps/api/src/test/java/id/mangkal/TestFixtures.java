package id.mangkal;

import id.mangkal.geo.GeoPoint;
import id.mangkal.geo.H3Grid;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;

public final class TestFixtures {

    public static final GeoPoint TEBET = new GeoPoint(-6.2263, 106.8530);
    private static final int RINGS = 6;
    private static final List<String> CATEGORIES = List.of("KANTOR", "SEKOLAH", "KOS", "TAMAN", "PASAR", "TRANSIT");

    private TestFixtures() {}

    public static void seedTebet(JdbcClient jdbc, H3Grid grid) {
        long home = grid.cellOf(TEBET);
        List<Long> cells = grid.disk(home, RINGS);
        for (int index = 0; index < cells.size(); index++) {
            long cell = cells.get(index);
            GeoPoint center = grid.centerOf(cell);
            insertCell(jdbc, grid, cell, center);
            insertPoi(jdbc, cell, center, new Poi(CATEGORIES.get(index % CATEGORIES.size()), index % 7 == 0));
            insertStopPoint(jdbc, cell, center);
        }
        jdbc.sql("update h3_cells c set poi_count = (select count(*) from pois p where p.cell = c.cell)")
                .update();
    }

    private static void insertCell(JdbcClient jdbc, H3Grid grid, long cell, GeoPoint center) {
        jdbc.sql("""
                insert into h3_cells (cell, boundary, center, kelurahan, in_service_area)
                values (:cell, ST_GeogFromText(:boundary), ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geography,
                        'Tebet Barat', true)
                on conflict do nothing
                """)
                .param("cell", cell)
                .param("boundary", grid.boundaryWkt(cell))
                .param("lat", center.lat())
                .param("lng", center.lng())
                .update();
    }

    private static void insertPoi(JdbcClient jdbc, long cell, GeoPoint center, Poi poi) {
        jdbc.sql("""
                insert into pois (id, source, source_id, name, category, competes_with, geom, cell)
                values (:id, 'OSM', :sourceId, :name, :category, :competes,
                        ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geography, :cell)
                on conflict do nothing
                """)
                .param("id", stableId("poi", cell))
                .param("sourceId", Long.toString(cell))
                .param("name", poi.category() + " " + cell)
                .param("category", poi.category())
                .param("competes", poi.isCoffeeCompetitor() ? "KOPI" : null)
                .param("lat", center.lat() + 0.0003)
                .param("lng", center.lng())
                .param("cell", cell)
                .update();
    }

    private static void insertStopPoint(JdbcClient jdbc, long cell, GeoPoint center) {
        jdbc.sql("""
                insert into stop_points (id, kind, label, geom, cell, sheltered, source)
                values (:id, 'JALAN_LINGKUNGAN', :label, ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geography, :cell,
                        false, 'OSM')
                on conflict (id) do update set active = true
                """)
                .param("id", stableId("stop", cell))
                .param("label", "Gang " + Long.toHexString(cell).substring(9))
                .param("lat", center.lat())
                .param("lng", center.lng())
                .param("cell", cell)
                .update();
    }

    private static UUID stableId(String kind, long cell) {
        return UUID.nameUUIDFromBytes((kind + cell).getBytes(StandardCharsets.UTF_8));
    }

    private record Poi(String category, boolean isCoffeeCompetitor) {}
}
