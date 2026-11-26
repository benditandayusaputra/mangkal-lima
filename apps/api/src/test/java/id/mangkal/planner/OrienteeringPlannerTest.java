package id.mangkal.planner;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class OrienteeringPlannerTest {

    private static final PlanLimits LIMITS = new PlanLimits(3, 2, 0.15);

    private final OrienteeringPlanner planner = new OrienteeringPlanner();

    @Test
    void EC_02_NoCandidatesMeansNoPlan() {
        PlanRequest request = new PlanRequest(List.of(), new int[0], new int[0][], LIMITS);

        assertThat(planner.plan(request)).isEmpty();
    }

    @Test
    void picksTheBetterSpotForEachPartOfTheDay() {
        double[] morning = {10, 10, 10, 10, 0, 0, 0, 0};
        double[] afternoon = {0, 0, 0, 0, 10, 10, 10, 10};
        PlanRequest request = new PlanRequest(List.of(morning, afternoon), new int[] {0, 0}, adjacent(2), LIMITS);

        PlanResult result = planner.plan(request).orElseThrow();

        assertThat(result.stops()).extracting(PlannedStop::candidate).containsExactly(0, 1);
        assertThat(result.stops().get(0).startSlot()).isZero();
    }

    @Test
    void EC_04_EveryStopLastsAtLeastTheMinimumStay() {
        double[] spiky = {10, 0, 10, 0, 10, 0};
        PlanRequest request = new PlanRequest(List.of(spiky, spiky.clone()), new int[] {0, 0}, adjacent(2), LIMITS);

        PlanResult result = planner.plan(request).orElseThrow();

        assertThat(result.stops()).allSatisfy(stop -> assertThat(stop.slots()).isGreaterThanOrEqualTo(2));
    }

    @Test
    void respectsTravelTimeBetweenStops() {
        double[] first = {10, 10, 0, 0, 0, 0};
        double[] second = {0, 0, 10, 10, 10, 10};
        int[][] farApart = {{0, 2}, {2, 0}};
        PlanRequest request = new PlanRequest(List.of(first, second), new int[] {0, 0}, farApart, LIMITS);

        PlanResult result = planner.plan(request).orElseThrow();

        for (int index = 1; index < result.stops().size(); index++) {
            PlannedStop previous = result.stops().get(index - 1);
            PlannedStop next = result.stops().get(index);
            assertThat(next.startSlot())
                    .isGreaterThanOrEqualTo(previous.endSlot() + farApart[previous.candidate()][next.candidate()]);
        }
    }

    @Test
    void neverExceedsVehicleStopLimit() {
        List<double[]> candidates = List.of(fill(12, 5), fill(12, 6), fill(12, 7), fill(12, 8));
        PlanRequest request = new PlanRequest(candidates, new int[4], adjacent(4), new PlanLimits(2, 2, 0));

        assertThat(planner.plan(request).orElseThrow().stops()).hasSizeLessThanOrEqualTo(2);
    }

    @Test
    void trialSwapReplacesWeakestStopWhenLossIsSmall() {
        double[] strong = fill(4, 10);
        double[] weak = {0, 0, 5, 5};
        double[] trial = {0, 0, 4.9, 4.9};
        PlanRequest request =
                new PlanRequest(List.of(strong, weak, trial), new int[3], adjacent(3), new PlanLimits(2, 2, 0));
        PlanResult main = new PlanResult(List.of(new PlannedStop(0, 0, 2, 10), new PlannedStop(1, 2, 4, 5)), 15);

        TrialPlan result = new TrialSwap(0.15).apply(main, request, Set.of(2)).orElseThrow();

        assertThat(result.trialStopIndex()).isEqualTo(1);
        assertThat(result.plan().stops().get(1).candidate()).isEqualTo(2);
    }

    @Test
    void fairnessOrderChangesDailyButIsStable() {
        UUID vendor = UUID.fromString("01936b2e-8c1f-7a3e-9d10-3f2b5c7a9e01");
        LocalDate today = LocalDate.of(2026, 11, 25);

        assertThat(FairnessOrder.key(vendor, today)).isEqualTo(FairnessOrder.key(vendor, today));
        assertThat(FairnessOrder.key(vendor, today)).isNotEqualTo(FairnessOrder.key(vendor, today.plusDays(1)));
    }

    static int[][] adjacent(int size) {
        return new int[size][size];
    }

    static double[] fill(int slots, double value) {
        double[] values = new double[slots];
        Arrays.fill(values, value);
        return values;
    }
}
