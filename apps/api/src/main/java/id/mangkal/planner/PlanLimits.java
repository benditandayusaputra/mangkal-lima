package id.mangkal.planner;

public record PlanLimits(int maxStops, int minStaySlots, double moveCostShare) {

    public PlanLimits {
        if (maxStops < 1 || minStaySlots < 1 || moveCostShare < 0) {
            throw new IllegalArgumentException("Plan limits must be positive");
        }
    }
}
