package id.mangkal.planner;

public record PlannedStop(int candidate, int startSlot, int endSlot, double value) {

    public int slots() {
        return endSlot - startSlot;
    }
}
