package id.mangkal.weather;

import id.mangkal.geo.GeoPoint;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

@Component
public class WeatherJob {

    private static final Logger LOG = LoggerFactory.getLogger(WeatherJob.class);

    private final OpenMeteoClient client;
    private final WeatherService service;
    private final WeatherGrid grid;

    WeatherJob(OpenMeteoClient client, WeatherService service, WeatherGrid grid) {
        this.client = client;
        this.service = service;
        this.grid = grid;
    }

    @Scheduled(cron = "0 5 * * * *", zone = "Asia/Jakarta")
    public void refresh() {
        int refreshed = 0;
        for (GeoPoint point : grid.points()) {
            try {
                List<HourlyWeather> hours = client.forecast(point);
                service.store(point, hours);
                refreshed++;
            } catch (RestClientException exception) {
                LOG.warn("Open-Meteo unavailable for {}: {}", grid.keyOf(point), exception.getMessage());
            }
        }
        LOG.info("Weather refreshed for {} grid points", refreshed);
    }
}
