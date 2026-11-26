package id.mangkal.weather;

import id.mangkal.geo.GeoPoint;
import id.mangkal.scoring.WeatherForecast;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

public final class WeatherOutlook {

    private final Map<String, WeatherForecast> byGridHour;
    private final Function<GeoPoint, String> gridKey;

    WeatherOutlook(Map<String, WeatherForecast> byGridHour, Function<GeoPoint, String> gridKey) {
        this.byGridHour = Map.copyOf(byGridHour);
        this.gridKey = gridKey;
    }

    public static WeatherOutlook empty() {
        return new WeatherOutlook(Map.of(), point -> "");
    }

    public Optional<WeatherForecast> at(GeoPoint point, OffsetDateTime instant) {
        return Optional.ofNullable(byGridHour.get(key(gridKey.apply(point), instant)));
    }

    static String key(String grid, OffsetDateTime instant) {
        return grid + "@" + instant.withOffsetSameInstant(ZoneOffset.UTC).truncatedTo(ChronoUnit.HOURS);
    }
}
