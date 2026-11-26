package id.mangkal.planner;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.IntStream;

public final class TrialSwap {

    private final double maxLossShare;

    public TrialSwap(double maxLossShare) {
        this.maxLossShare = maxLossShare;
    }

    public Optional<TrialPlan> apply(PlanResult plan, PlanRequest request, Set<Integer> trialCandidates) {
        int weakest = IntStream.range(0, plan.stops().size())
                .boxed()
                .min(Comparator.comparingDouble(index -> plan.stops().get(index).value()))
                .orElseThrow();
        PlannedStop replaced = plan.stops().get(weakest);
        Set<Integer> used =
                Set.copyOf(plan.stops().stream().map(PlannedStop::candidate).toList());
        return trialCandidates.stream()
                .filter(candidate -> !used.contains(candidate))
                .filter(candidate -> fits(plan, request, weakest, candidate))
                .map(candidate -> valued(request, replaced, candidate))
                .max(Comparator.comparingDouble(PlannedStop::value))
                .filter(trial -> plan.total() - replaced.value() + trial.value() >= plan.total() * (1 - maxLossShare))
                .map(trial -> new TrialPlan(replace(plan, weakest, trial), weakest));
    }

    private static boolean fits(PlanResult plan, PlanRequest request, int index, int candidate) {
        List<PlannedStop> stops = plan.stops();
        PlannedStop slot = stops.get(index);
        int arrival = index == 0
                ? request.homeTravel(candidate)
                : stops.get(index - 1).endSlot()
                        + request.travel(stops.get(index - 1).candidate(), candidate);
        if (arrival > slot.startSlot()) {
            return false;
        }
        return index == stops.size() - 1
                || slot.endSlot()
                                + request.travel(candidate, stops.get(index + 1).candidate())
                        <= stops.get(index + 1).startSlot();
    }

    private static PlannedStop valued(PlanRequest request, PlannedStop replaced, int candidate) {
        double value = 0;
        for (int slot = replaced.startSlot(); slot < replaced.endSlot(); slot++) {
            value += request.value(candidate, slot) * OrienteeringPlanner.HOURS_PER_SLOT;
        }
        return new PlannedStop(candidate, replaced.startSlot(), replaced.endSlot(), value);
    }

    private static PlanResult replace(PlanResult plan, int index, PlannedStop trial) {
        List<PlannedStop> stops = new ArrayList<>(plan.stops());
        double total = plan.total() - stops.get(index).value() + trial.value();
        stops.set(index, trial);
        return new PlanResult(stops, total);
    }
}
