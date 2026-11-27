package id.mangkal.data;

import static org.assertj.core.api.Assertions.assertThat;

import id.mangkal.PostgisContainerTest;
import id.mangkal.TestFixtures;
import id.mangkal.geo.GeoPoint;
import id.mangkal.geo.H3Grid;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.jdbc.core.simple.JdbcClient;

class SeedLoaderIntegrationTest extends PostgisContainerTest {

    @Autowired
    private SeedService seeds;

    @Autowired
    private BaseScoreJob baseScores;

    @Autowired
    private ActiveModel model;

    @Autowired
    private JdbcClient jdbc;

    @Autowired
    private H3Grid grid;

    @TempDir
    private Path directory;

    @Test
    void newSeedIsLoadedThenScored() throws IOException {
        long home = grid.cellOf(TestFixtures.TEBET);
        GeoPoint center = grid.centerOf(home);
        writeSeed(home, center);
        String version = "test-" + UUID.randomUUID();
        SeedLoader loader = new SeedLoader(
                new SeedProperties(true, directory.toString()), new DataVersion(version), seeds, baseScores);

        loader.run(new DefaultApplicationArguments());

        assertThat(seeds.isLoaded(version)).isTrue();
        Integer scored = jdbc.sql(
                        "select count(*) from cell_base_score where model_version = :version and cell = :cell")
                .param("version", model.version())
                .param("cell", home)
                .query(Integer.class)
                .single();
        assertThat(scored).isPositive();
    }

    @Test
    void reloadingReplacesSeededPoisAndRetiresOldStops() throws IOException {
        long home = grid.cellOf(TestFixtures.TEBET);
        GeoPoint center = grid.centerOf(home);
        writeSeed(home, center);
        seeds.loadCells(directory.resolve("cells.csv"));
        seeds.loadPois(directory.resolve("pois.csv"));
        seeds.loadStopPoints(directory.resolve("stop_points.csv"));
        GeoPoint moved = new GeoPoint(center.lat() + 0.0003, center.lng());
        Files.writeString(
                directory.resolve("pois.csv"),
                "source,source_id,name,category,competes_with,lat,lng\nOVERTURE,seed-test-new,Masjid Baru,IBADAH,,"
                        + moved.lat() + "," + moved.lng() + "\n");
        Files.writeString(
                directory.resolve("stop_points.csv"),
                "label,lat,lng\ndekat Masjid Baru," + moved.lat() + "," + moved.lng() + "\n");

        seeds.loadPois(directory.resolve("pois.csv"));
        seeds.loadStopPoints(directory.resolve("stop_points.csv"));
        seeds.loadPois(directory.resolve("missing.csv"));

        assertThat(count("select count(*) from pois where source_id = 'node/seed-test'"))
                .isZero();
        assertThat(count("select count(*) from pois where source_id = 'seed-test-new'"))
                .isOne();
        assertThat(count("select count(*) from stop_points where label = 'depan SD Tebet Barat 01' and active"))
                .isZero();
        assertThat(count("select count(*) from stop_points where label = 'dekat Masjid Baru' and active"))
                .isOne();
    }

    @Test
    void recomputingScoresDropsOtherModelVersions() {
        TestFixtures.seedTebet(jdbc, grid);
        jdbc.sql(
                        "insert into model_versions (id, params, data_version) values ('m-lama', '{}', 'lama') on conflict do nothing")
                .update();
        jdbc.sql("""
                insert into cell_base_score (model_version, product, day_type, hour, cell, demand, competitors, top_components)
                values ('m-lama', 'KOPI', 'WEEKDAY', 7, :cell, 1, 0, '[]')
                on conflict do nothing
                """).param("cell", grid.cellOf(TestFixtures.TEBET)).update();

        baseScores.run();

        assertThat(count("select count(*) from cell_base_score where model_version = 'm-lama'"))
                .isZero();
        assertThat(count("select count(*) from cell_base_score where model_version <> 'm-lama'"))
                .isPositive();
    }

    private int count(String sql) {
        Integer value = jdbc.sql(sql).query(Integer.class).single();
        return value == null ? 0 : value;
    }

    private void writeSeed(long home, GeoPoint center) throws IOException {
        String cells = grid.disk(home, 1).stream()
                .map(cell -> grid.toHex(cell) + ",Tebet Barat,true")
                .collect(Collectors.joining("\n"));
        Files.writeString(directory.resolve("cells.csv"), "cell,kelurahan,in_service_area\n" + cells + "\n");
        Files.writeString(
                directory.resolve("pois.csv"),
                "source,source_id,name,category,competes_with,lat,lng\nOSM,node/seed-test,\"SD Tebet Barat 01, Pagi\",SEKOLAH,,"
                        + center.lat() + "," + center.lng() + "\n");
        Files.writeString(
                directory.resolve("stop_points.csv"),
                "label,lat,lng,kind,osm_way_id,sheltered,capacity\ndepan SD Tebet Barat 01," + center.lat() + ","
                        + center.lng() + ",JALAN_LINGKUNGAN,1,false,\n");
        Files.writeString(
                directory.resolve("holidays.csv"), "day,name,kind\n2026-12-25,Kelahiran Yesus Kristus,LIBUR\n");
    }
}
