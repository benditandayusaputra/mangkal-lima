package id.mangkal.plan;

import id.mangkal.data.ActiveModel;
import id.mangkal.map.HeatLayerService;
import id.mangkal.map.ReasonText;
import id.mangkal.plan.PlanComposer.Assembly;
import id.mangkal.planner.PlannedStop;
import id.mangkal.scoring.Confidence;
import id.mangkal.scoring.ProductType;
import id.mangkal.scoring.ReasonBuilder;
import id.mangkal.scoring.ReasonContext;
import id.mangkal.scoring.ScoreInputs;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import org.springframework.stereotype.Component;

@Component
class StopFactory {

    private final HeatLayerService heat;
    private final ReasonText reasonText;
    private final ActiveModel model;

    StopFactory(HeatLayerService heat, ReasonText reasonText, ActiveModel model) {
        this.heat = heat;
        this.reasonText = reasonText;
        this.model = model;
    }

    List<ComposedStop> build(Assembly assembly, List<PlannedStop> planned, StopRoute route, int trialIndex) {
        return IntStream.range(0, planned.size())
                .mapToObj(index -> build(assembly, planned.get(index), route, index == trialIndex))
                .toList();
    }

    private ComposedStop build(Assembly assembly, PlannedStop planned, StopRoute route, boolean isTrial) {
        StopCandidate candidate = assembly.scored().get(planned.candidate()).candidate();
        WorkWindow window = assembly.request().window();
        OffsetDateTime startsAt = window.slotStart(planned.startSlot());
        SlotScore score = assembly.scorer().score(candidate, startsAt);
        ProductType product = assembly.request().vendor().product();
        boolean isSupported =
                model.formula().isSupportedByReports(score.quality().reports(), candidate.poiCount());
        return new ComposedStop(
                candidate.stopPointId(),
                candidate.cell(),
                route,
                startsAt,
                window.slotStart(planned.endSlot()),
                heat.percentile(product, score.dayType(), score.hour(), candidate.cell()),
                components(score, planned),
                reasons(assembly, candidate, score, isSupported),
                isSupported ? Confidence.DIDUKUNG_LAPORAN : Confidence.PERKIRAAN,
                isTrial);
    }

    private List<String> reasons(Assembly assembly, StopCandidate candidate, SlotScore score, boolean isSupported) {
        ScoreInputs inputs = score.inputs();
        ReasonContext context = new ReasonContext(
                score.dayType(),
                score.hour(),
                score.base().components(),
                (int) Math.round(inputs.competitors() + inputs.occupancy()),
                isSupported && score.quality().meanRelative() > 0,
                candidate.isSheltered()
                        && assembly.scorer()
                                .isRainy(candidate, assembly.request().window().start()));
        return reasonText.render(
                new ReasonBuilder().build(context), assembly.request().vendor().product());
    }

    private static Map<String, Double> components(SlotScore score, PlannedStop planned) {
        ScoreInputs inputs = score.inputs();
        Map<String, Double> components = new LinkedHashMap<>();
        components.put("demand", inputs.demand());
        components.put("competitors", inputs.competitors());
        components.put("occupancy", inputs.occupancy());
        components.put("weatherMultiplier", inputs.weatherMultiplier());
        components.put("eventMultiplier", inputs.eventMultiplier());
        components.put("qualityHat", inputs.qualityHat());
        components.put("reports", (double) score.quality().reports());
        components.put("slotScore", score.value());
        components.put("stopValue", planned.value());
        return components;
    }
}
