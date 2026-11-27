package id.mangkal.data;

import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(2)
class SeedLoader implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(SeedLoader.class);

    private final SeedProperties properties;
    private final DataVersion dataVersion;
    private final SeedService seeds;
    private final BaseScoreJob baseScores;

    SeedLoader(SeedProperties properties, DataVersion dataVersion, SeedService seeds, BaseScoreJob baseScores) {
        this.properties = properties;
        this.dataVersion = dataVersion;
        this.seeds = seeds;
        this.baseScores = baseScores;
    }

    @Override
    public void run(ApplicationArguments arguments) {
        if (!properties.onStart() || DataVersion.NONE.equals(dataVersion.value())) {
            return;
        }
        if (seeds.isLoaded(dataVersion.value())) {
            LOG.info("Seed {} already loaded", dataVersion.value());
            return;
        }
        Path directory = Path.of(properties.directory());
        int cells = seeds.loadCells(directory.resolve("cells.csv"));
        int pois = seeds.loadPois(directory.resolve("pois.csv"));
        int stops = seeds.loadStopPoints(directory.resolve("stop_points.csv"));
        int holidays = seeds.loadHolidays(directory.resolve("holidays.csv"));
        seeds.markLoaded(dataVersion.value());
        LOG.info(
                "Seed {} loaded: {} cells, {} POIs, {} stop points, {} holidays",
                dataVersion.value(),
                cells,
                pois,
                stops,
                holidays);
        baseScores.run();
    }
}
