package id.mangkal.planner;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.List;
import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;
import net.jqwik.api.constraints.IntRange;

class PlannerPropertiesTest {

    private static final int SLOTS = 16;

    @Property(tries = 200)
    void plannedStopsNeverOverlapAndStayInsideWorkHours(
            @ForAll("candidates") List<double[]> candidates,
            @ForAll @IntRange(min = 1, max = 4) int maxStops,
            @ForAll @IntRange(max = 2) int travel) {
        int count = candidates.size();
        int[][] matrix = new int[count][count];
        for (int[] row : matrix) {
            Arrays.fill(row, travel);
        }
        PlanRequest request = new PlanRequest(candidates, new int[count], matrix, new PlanLimits(maxStops, 2, 0.15));

        new OrienteeringPlanner().plan(request).ifPresent(result -> {
            assertThat(result.stops()).hasSizeLessThanOrEqualTo(maxStops);
            for (int index = 0; index < result.stops().size(); index++) {
                PlannedStop stop = result.stops().get(index);
                assertThat(stop.startSlot()).isGreaterThanOrEqualTo(0);
                assertThat(stop.endSlot()).isLessThanOrEqualTo(SLOTS);
                assertThat(stop.slots()).isGreaterThanOrEqualTo(2);
                if (index > 0) {
                    assertThat(stop.startSlot())
                            .isGreaterThanOrEqualTo(
                                    result.stops().get(index - 1).endSlot());
                }
            }
        });
    }

    @Provide
    Arbitrary<List<double[]>> candidates() {
        Arbitrary<double[]> values =
                Arbitraries.doubles().between(0, 10).array(double[].class).ofSize(SLOTS);
        return values.list().ofMinSize(1).ofMaxSize(6);
    }
}
