package id.mangkal.data;

final class SeedSql {

    static final String CELLS = """
            insert into h3_cells (cell, boundary, center, kelurahan, in_service_area)
            values (:cell, ST_GeogFromText(:boundary), ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geography,
                    :kelurahan, :inServiceArea)
            on conflict (cell) do update set kelurahan = excluded.kelurahan,
                in_service_area = excluded.in_service_area
            """;

    static final String POIS = """
            insert into pois (id, source, source_id, name, category, competes_with, geom, cell)
            values (:id, :source, :sourceId, :name, :category, :competesWith,
                    ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geography, :cell)
            on conflict (source, source_id) do update set name = excluded.name, category = excluded.category,
                competes_with = excluded.competes_with, geom = excluded.geom, cell = excluded.cell
            """;

    static final String STOP_POINTS = """
            insert into stop_points (id, kind, label, geom, cell, osm_way_id, sheltered, capacity, source)
            values (:id, :kind, :label, ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geography, :cell,
                    :osmWayId, :sheltered, :capacity, 'OSM')
            on conflict (id) do update set kind = excluded.kind, label = excluded.label,
                sheltered = excluded.sheltered, capacity = excluded.capacity, active = true
            """;

    static final String CLEAR_SEEDED_POIS = "delete from pois where source <> 'ADMIN'";

    static final String RETIRE_SEEDED_STOPS = "update stop_points set active = false where source = 'OSM' and active";

    static final String HOLIDAYS = """
            insert into holidays (day, name, kind) values (:day, :name, :kind)
            on conflict (day) do update set name = excluded.name, kind = excluded.kind
            """;

    static final String POI_COUNTS = """
            update h3_cells c set poi_count = coalesce((select count(*) from pois p where p.cell = c.cell), 0)
            """;

    private SeedSql() {}
}
