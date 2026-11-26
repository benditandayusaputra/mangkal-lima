package id.mangkal.planner;

import java.util.Arrays;

final class DpTable {

    static final int NO_PARENT = -1;
    static final int FROM_WAIT = -2;

    private final double[][][] values;
    private final int[][][] parentStart;
    private final int[][][] parentCandidate;
    private final int[][][] parentLength;

    DpTable(int slots, int candidates, int stops) {
        values = new double[slots + 1][candidates][stops];
        parentStart = new int[slots + 1][candidates][stops];
        parentCandidate = new int[slots + 1][candidates][stops];
        parentLength = new int[slots + 1][candidates][stops];
        for (int slot = 0; slot <= slots; slot++) {
            for (int candidate = 0; candidate < candidates; candidate++) {
                Arrays.fill(values[slot][candidate], Double.NEGATIVE_INFINITY);
                Arrays.fill(parentStart[slot][candidate], NO_PARENT);
            }
        }
    }

    double value(State state) {
        return values[state.slot()][state.candidate()][state.stops()];
    }

    boolean isReachable(State state) {
        return value(state) > Double.NEGATIVE_INFINITY;
    }

    void start(State state) {
        values[state.slot()][state.candidate()][state.stops()] = 0;
    }

    void offer(State state, double value, Parent parent) {
        if (value <= value(state)) {
            return;
        }
        values[state.slot()][state.candidate()][state.stops()] = value;
        parentStart[state.slot()][state.candidate()][state.stops()] = parent.startSlot();
        parentCandidate[state.slot()][state.candidate()][state.stops()] = parent.candidate();
        parentLength[state.slot()][state.candidate()][state.stops()] = parent.length();
    }

    Parent parent(State state) {
        return new Parent(
                parentStart[state.slot()][state.candidate()][state.stops()],
                parentCandidate[state.slot()][state.candidate()][state.stops()],
                parentLength[state.slot()][state.candidate()][state.stops()]);
    }

    record State(int slot, int candidate, int stops) {}

    record Parent(int startSlot, int candidate, int length) {

        boolean isWait() {
            return startSlot == FROM_WAIT;
        }

        boolean isOrigin() {
            return startSlot == NO_PARENT;
        }
    }
}
