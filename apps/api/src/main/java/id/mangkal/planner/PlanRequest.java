package id.mangkal.planner;

import java.util.Arrays;
import java.util.List;

public final class PlanRequest {

    private final double[][] slotValues;
    private final int[] homeTravelSlots;
    private final int[][] travelSlots;
    private final PlanLimits limits;

    public PlanRequest(List<double[]> slotValues, int[] homeTravelSlots, int[][] travelSlots, PlanLimits limits) {
        if (homeTravelSlots.length != slotValues.size() || travelSlots.length != slotValues.size()) {
            throw new IllegalArgumentException("Travel matrices must match the candidate count");
        }
        this.slotValues = slotValues.stream().map(double[]::clone).toArray(double[][]::new);
        this.homeTravelSlots = homeTravelSlots.clone();
        this.travelSlots = Arrays.stream(travelSlots).map(int[]::clone).toArray(int[][]::new);
        this.limits = limits;
    }

    public int candidateCount() {
        return slotValues.length;
    }

    public int slotCount() {
        return slotValues.length == 0 ? 0 : slotValues[0].length;
    }

    public double value(int candidate, int slot) {
        return slotValues[candidate][slot];
    }

    public int homeTravel(int candidate) {
        return homeTravelSlots[candidate];
    }

    public int travel(int from, int to) {
        return travelSlots[from][to];
    }

    public PlanLimits limits() {
        return limits;
    }
}
