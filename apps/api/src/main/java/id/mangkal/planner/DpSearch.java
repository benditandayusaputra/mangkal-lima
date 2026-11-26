package id.mangkal.planner;

import id.mangkal.planner.DpTable.Parent;
import id.mangkal.planner.DpTable.State;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

final class DpSearch {

    private final PlanRequest request;
    private final PlanLimits limits;
    private final double moveCost;
    private final int slots;
    private final DpTable table;
    private double bestValue = Double.NEGATIVE_INFINITY;
    private @Nullable State bestState;
    private int bestLength;

    DpSearch(PlanRequest request, double moveCost) {
        this.request = request;
        this.limits = request.limits();
        this.moveCost = moveCost;
        this.slots = request.slotCount();
        this.table = new DpTable(slots, request.candidateCount(), limits.maxStops());
    }

    Optional<PlanResult> run() {
        seedArrivals();
        for (int slot = 0; slot < slots; slot++) {
            for (int candidate = 0; candidate < request.candidateCount(); candidate++) {
                expandStopsAt(slot, candidate);
            }
        }
        State end = bestState;
        if (end == null) {
            return Optional.empty();
        }
        return Optional.of(new PlanResult(reconstruct(end, bestLength), bestValue));
    }

    private void seedArrivals() {
        for (int candidate = 0; candidate < request.candidateCount(); candidate++) {
            int arrival = request.homeTravel(candidate);
            if (arrival >= 0 && arrival + limits.minStaySlots() <= slots) {
                table.start(new State(arrival, candidate, 0));
            }
        }
    }

    private void expandStopsAt(int slot, int candidate) {
        for (int stops = 0; stops < limits.maxStops(); stops++) {
            State state = new State(slot, candidate, stops);
            if (table.isReachable(state)) {
                waitOneSlot(state);
                stay(state);
            }
        }
    }

    private void waitOneSlot(State state) {
        if (state.slot() + 1 + limits.minStaySlots() <= slots) {
            table.offer(
                    new State(state.slot() + 1, state.candidate(), state.stops()),
                    table.value(state),
                    new Parent(DpTable.FROM_WAIT, state.candidate(), 0));
        }
    }

    private void stay(State state) {
        double total = table.value(state);
        for (int length = 1; state.slot() + length <= slots; length++) {
            total += request.value(state.candidate(), state.slot() + length - 1) * OrienteeringPlanner.HOURS_PER_SLOT;
            if (length >= limits.minStaySlots()) {
                considerEnding(state, length, total);
                moveOn(state, length, total - moveCost);
            }
        }
    }

    private void considerEnding(State state, int length, double total) {
        if (total > bestValue) {
            bestValue = total;
            bestState = state;
            bestLength = length;
        }
    }

    private void moveOn(State state, int length, double value) {
        if (state.stops() + 1 >= limits.maxStops()) {
            return;
        }
        for (int next = 0; next < request.candidateCount(); next++) {
            int arrival = state.slot() + length + request.travel(state.candidate(), next);
            if (next != state.candidate() && arrival + limits.minStaySlots() <= slots) {
                table.offer(
                        new State(arrival, next, state.stops() + 1),
                        value,
                        new Parent(state.slot(), state.candidate(), length));
            }
        }
    }

    private List<PlannedStop> reconstruct(State end, int length) {
        List<PlannedStop> stops = new ArrayList<>();
        stops.add(stopOf(end.candidate(), end.slot(), length));
        State state = end;
        Parent parent = table.parent(state);
        while (!parent.isOrigin()) {
            if (parent.isWait()) {
                state = new State(state.slot() - 1, state.candidate(), state.stops());
            } else {
                stops.add(stopOf(parent.candidate(), parent.startSlot(), parent.length()));
                state = new State(parent.startSlot(), parent.candidate(), state.stops() - 1);
            }
            parent = table.parent(state);
        }
        Collections.reverse(stops);
        return stops;
    }

    private PlannedStop stopOf(int candidate, int startSlot, int length) {
        double value = 0;
        for (int slot = startSlot; slot < startSlot + length; slot++) {
            value += request.value(candidate, slot) * OrienteeringPlanner.HOURS_PER_SLOT;
        }
        return new PlannedStop(candidate, startSlot, startSlot + length, value);
    }
}
