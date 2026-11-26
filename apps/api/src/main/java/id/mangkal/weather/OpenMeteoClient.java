package id.mangkal.weather;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import id.mangkal.geo.GeoPoint;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.stream.IntStream;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
class OpenMeteoClient {

    private static final String FORECAST_URL = "https://api.open-meteo.com/v1/forecast?latitude={lat}&longitude={lng}"
            + "&hourly=precipitation,precipitation_probability,temperature_2m&timezone=UTC&forecast_days=2";

    private final RestClient http;

    OpenMeteoClient(RestClient http) {
        this.http = http;
    }

    List<HourlyWeather> forecast(GeoPoint point) {
        Forecast forecast = http.get()
                .uri(FORECAST_URL, point.lat(), point.lng())
                .retrieve()
                .body(Forecast.class);
        if (forecast == null || forecast.hourly() == null) {
            return List.of();
        }
        Hourly hourly = forecast.hourly();
        return IntStream.range(0, hourly.time().size())
                .mapToObj(index -> new HourlyWeather(
                        LocalDateTime.parse(hourly.time().get(index)).atOffset(ZoneOffset.UTC),
                        valueOr(hourly.precipitation(), index),
                        (int) Math.round(valueOr(hourly.precipitationProbability(), index)),
                        valueOr(hourly.temperature(), index)))
                .toList();
    }

    private static double valueOr(@Nullable List<@Nullable Double> values, int index) {
        if (values == null || index >= values.size()) {
            return 0;
        }
        Double value = values.get(index);
        return value == null ? 0 : value;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Forecast(@Nullable Hourly hourly) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Hourly(
            List<String> time,
            @Nullable List<@Nullable Double> precipitation,

            @JsonProperty("precipitation_probability") @Nullable
            List<@Nullable Double> precipitationProbability,

            @JsonProperty("temperature_2m") @Nullable List<@Nullable Double> temperature) {}
}
