package id.mangkal.plan;

import id.mangkal.common.Jakarta;
import id.mangkal.data.ActiveModel;
import id.mangkal.geo.H3Grid;
import id.mangkal.map.CellQuality;
import id.mangkal.plan.ContextKeys.BaseKey;
import id.mangkal.plan.ContextKeys.FeedbackKey;
import id.mangkal.plan.ContextKeys.QualityKey;
import id.mangkal.scoring.DayClass;
import id.mangkal.scoring.DayType;
import id.mangkal.scoring.HourBucket;
import id.mangkal.scoring.ScoreFormula;
import id.mangkal.scoring.ScoreInputs;
import id.mangkal.scoring.WeatherMultiplier;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

final class SlotScorer {

    private final ActiveModel model;
    private final ScoreFormula formula;
    private final WeatherMultiplier weather;
    private final PlanningContext context;
    private final H3Grid grid;
    private final Map<Long, Set<Long>> neighbors = new HashMap<>();

    SlotScorer(ActiveModel model, PlanningContext context, H3Grid grid) {
        this.model = model;
        this.formula = model.formula();
        this.weather = model.weatherMultiplier();
        this.context = context;
        this.grid = grid;
    }

    SlotScore score(StopCandidate candidate, OffsetDateTime at) {
        OffsetDateTime local = Jakarta.local(at);
        DayType dayType = context.dayTypeOf(local.toLocalDate());
        int hour = local.getHour();
        HourBucket bucket = HourBucket.of(hour);
        CellBase base = context.base(new BaseKey(candidate.cell(), dayType, hour));
        CellQuality quality = context.quality(new QualityKey(candidate.cell(), bucket, DayClass.of(dayType)));
        ScoreInputs inputs = new ScoreInputs(
                        base.demand(),
                        base.competitors(),
                        occupancy(candidate.cell(), at),
                        weatherMultiplier(candidate, at),
                        eventMultiplier(candidate, at),
                        formula.qualityHat(quality.reports(), quality.meanRelative()))
                .withCompetitors(extraCompetitors(candidate, bucket));
        double penalty = context.actions().isLowered(candidate.stopPointId())
                ? model.scoring().actions().priorityPenalty()
                : 1;
        return new SlotScore(formula.score(inputs) * penalty, inputs, base, quality, dayType, hour);
    }

    boolean isRainy(StopCandidate candidate, OffsetDateTime at) {
        return context.weather()
                .at(candidate.location(), at)
                .map(weather::isRainy)
                .orElse(false);
    }

    private double extraCompetitors(StopCandidate candidate, HourBucket bucket) {
        double feedback = formula.competitionFeedback(context.feedback(new FeedbackKey(candidate.cell(), bucket)));
        double flagged = context.actions().isFlagged(candidate.stopPointId())
                ? model.scoring().actions().flaggedCompetitors()
                : 0;
        return feedback + flagged;
    }

    private double occupancy(long cell, OffsetDateTime at) {
        Set<Long> around = neighbors.computeIfAbsent(cell, key -> Set.copyOf(grid.neighbors(key)));
        int same = 0;
        int nearby = 0;
        for (OccupiedSlot slot : context.occupancy()) {
            if (slot.covers(at) && slot.cell() == cell) {
                same++;
            } else if (slot.covers(at) && around.contains(slot.cell())) {
                nearby++;
            }
        }
        return formula.occupancy(same, nearby);
    }

    private double weatherMultiplier(StopCandidate candidate, OffsetDateTime at) {
        return context.weather()
                .at(candidate.location(), at)
                .map(forecast -> weather.of(forecast, candidate.isSheltered()))
                .orElse(1.0);
    }

    private double eventMultiplier(StopCandidate candidate, OffsetDateTime at) {
        return context.events().stream()
                .filter(event -> event.covers(candidate.location(), at))
                .mapToDouble(ActiveEvent::multiplier)
                .max()
                .orElse(1);
    }
}
