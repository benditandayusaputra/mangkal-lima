package id.mangkal.plan;

import id.mangkal.data.ActiveModel;
import id.mangkal.weather.WeatherService;
import java.time.LocalDate;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class PlanningContextLoader {

    private final PlanningContextRepository repository;
    private final WeatherService weather;
    private final ActiveModel model;

    PlanningContextLoader(PlanningContextRepository repository, WeatherService weather, ActiveModel model) {
        this.repository = repository;
        this.weather = weather;
        this.model = model;
    }

    @Transactional(readOnly = true)
    PlanningContext load(PlanningVendor vendor, WorkWindow window, Set<Long> cells, String version) {
        LocalDate date = window.start().toLocalDate();
        return new PlanningContext(
                repository.baseScores(version, vendor.product(), cells),
                repository.qualities(vendor.product(), cells),
                repository.competitionFeedback(vendor.product(), cells),
                repository.occupancy(vendor.product(), date, vendor.id()),
                repository.events(window.start(), window.end()),
                repository.actions(
                        vendor.product(), (int) model.scoring().actions().flaggedCompetitors()),
                weather.outlook(window.start(), window.end()),
                repository.holidays(date, date.plusDays(1)));
    }
}
