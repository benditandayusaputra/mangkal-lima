package id.mangkal.plan;

import id.mangkal.common.Jakarta;
import id.mangkal.data.ActiveModel;
import id.mangkal.plan.ReplanTargets.UpcomingStop;
import id.mangkal.scoring.WeatherMultiplier;
import id.mangkal.weather.WeatherOutlook;
import id.mangkal.weather.WeatherService;
import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
class WeatherReplanJob {

    private final ReplanTargets targets;
    private final ReplanQueue queue;
    private final WeatherService weather;
    private final ActiveModel model;
    private final Clock clock;

    WeatherReplanJob(ReplanTargets targets, ReplanQueue queue, WeatherService weather, ActiveModel model, Clock clock) {
        this.targets = targets;
        this.queue = queue;
        this.weather = weather;
        this.model = model;
        this.clock = clock;
    }

    @Scheduled(cron = "0 30 6-18/2 * * *", zone = "Asia/Jakarta")
    void checkWeather() {
        OffsetDateTime now = Jakarta.now(clock);
        LocalDate today = now.toLocalDate();
        List<UpcomingStop> upcoming = targets.upcoming(today, now);
        if (upcoming.isEmpty()) {
            return;
        }
        WeatherOutlook outlook = weather.outlook(now, now.plusDays(1));
        WeatherMultiplier multiplier = model.weatherMultiplier();
        double threshold = model.planner().replanWeatherDelta();
        List<UUID> changed = upcoming.stream()
                .filter(stop -> outlook.at(stop.location(), stop.startsAt())
                        .map(forecast ->
                                Math.abs(multiplier.of(forecast, stop.isSheltered()) - stop.multiplier()) > threshold)
                        .orElse(false))
                .map(UpcomingStop::vendorId)
                .distinct()
                .toList();
        queue.queueVendors(changed, PlanChange.WEATHER);
    }
}
