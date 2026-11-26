package id.mangkal.plan;

import id.mangkal.map.CellQuality;
import id.mangkal.plan.ContextKeys.BaseKey;
import id.mangkal.plan.ContextKeys.FeedbackKey;
import id.mangkal.plan.ContextKeys.QualityKey;
import id.mangkal.scoring.DayType;
import id.mangkal.scoring.DayTypes;
import id.mangkal.weather.WeatherOutlook;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

record PlanningContext(
        Map<BaseKey, CellBase> baseScores,
        Map<QualityKey, CellQuality> qualities,
        Map<FeedbackKey, Integer> feedback,
        List<OccupiedSlot> occupancy,
        List<ActiveEvent> events,
        ActionEffects actions,
        WeatherOutlook weather,
        Set<LocalDate> holidays) {

    PlanningContext {
        baseScores = Map.copyOf(baseScores);
        qualities = Map.copyOf(qualities);
        feedback = Map.copyOf(feedback);
        occupancy = List.copyOf(occupancy);
        events = List.copyOf(events);
        holidays = Set.copyOf(holidays);
    }

    DayType dayTypeOf(LocalDate date) {
        return DayTypes.of(date, holidays.contains(date), false);
    }

    CellBase base(BaseKey key) {
        return baseScores.getOrDefault(key, CellBase.EMPTY);
    }

    CellQuality quality(QualityKey key) {
        return qualities.getOrDefault(key, CellQuality.NONE);
    }

    int feedback(FeedbackKey key) {
        return feedback.getOrDefault(key, 0);
    }
}
