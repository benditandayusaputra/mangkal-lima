package id.mangkal.planner;

import java.util.Optional;
import java.util.stream.IntStream;

public final class OrienteeringPlanner {

    static final double HOURS_PER_SLOT = 0.5;

    public Optional<PlanResult> plan(PlanRequest request) {
        if (request.candidateCount() == 0 || request.slotCount() == 0) {
            return Optional.empty();
        }
        return new DpSearch(request, moveCost(request)).run();
    }

    static double moveCost(PlanRequest request) {
        double bestMean = IntStream.range(0, request.candidateCount())
                .mapToDouble(candidate -> IntStream.range(0, request.slotCount())
                        .mapToDouble(slot -> request.value(candidate, slot))
                        .average()
                        .orElse(0))
                .max()
                .orElse(0);
        return request.limits().moveCostShare() * bestMean * HOURS_PER_SLOT;
    }
}
