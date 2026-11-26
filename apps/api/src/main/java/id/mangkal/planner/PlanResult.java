package id.mangkal.planner;

import java.util.List;

public record PlanResult(List<PlannedStop> stops, double total) {

    public PlanResult {
        stops = List.copyOf(stops);
    }

    public PlannedStop first() {
        return stops.get(0);
    }
}
