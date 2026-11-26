package id.mangkal.weather;

import id.mangkal.common.Jakarta;
import id.mangkal.geo.GeoPoint;
import id.mangkal.scoring.WeatherForecast;
import java.time.Clock;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WeatherService {

    private static final Duration FRESHNESS = Duration.ofHours(6);

    private final WeatherRepository repository;
    private final WeatherGrid grid;
    private final Clock clock;

    WeatherService(WeatherRepository repository, WeatherGrid grid, Clock clock) {
        this.repository = repository;
        this.grid = grid;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public Optional<WeatherForecast> forecast(GeoPoint point, OffsetDateTime at) {
        OffsetDateTime hour = at.withOffsetSameInstant(ZoneOffset.UTC).truncatedTo(ChronoUnit.HOURS);
        return repository.find(grid.keyOf(point), hour, Jakarta.now(clock).minus(FRESHNESS));
    }

    @Transactional(readOnly = true)
    public WeatherOutlook outlook(OffsetDateTime from, OffsetDateTime to) {
        return new WeatherOutlook(
                repository.findBetween(from, to, Jakarta.now(clock).minus(FRESHNESS)), grid::keyOf);
    }

    @Transactional
    void store(GeoPoint point, List<HourlyWeather> hours) {
        repository.upsert(grid.keyOf(point), hours, Jakarta.now(clock));
    }
}
