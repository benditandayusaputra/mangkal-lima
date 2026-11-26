package id.mangkal.scoring;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.Combinators;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;
import net.jqwik.api.constraints.DoubleRange;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.constraints.Size;

class ScoringPropertiesTest {

    private static final ScoreKey KEY = new ScoreKey(ProductType.KOPI, DayType.WEEKDAY, 12);

    private final BaseScoreCalculator calculator = TestModels.calculator();
    private final ScoreFormula formula = new ScoreFormula(TestModels.parameters());

    @Property
    void addingPoiNeverLowersDemand(@ForAll("pois") List<NearbyPoi> pois, @ForAll("poi") NearbyPoi extra) {
        List<NearbyPoi> more = new ArrayList<>(pois);
        more.add(extra);

        assertThat(calculator.score(KEY, more).demand())
                .isGreaterThanOrEqualTo(calculator.score(KEY, pois).demand());
    }

    @Property
    void addingCompetitorNeverRaisesScore(
            @ForAll @DoubleRange(min = 0, max = 50) double demand,
            @ForAll @DoubleRange(min = 0, max = 10) double competitors,
            @ForAll @DoubleRange(min = 0, max = 5) double extra) {
        double before = formula.score(new ScoreInputs(demand, competitors, 0, 1, 1, 0));
        double after = formula.score(new ScoreInputs(demand, competitors + extra, 0, 1, 1, 0));

        assertThat(after).isLessThanOrEqualTo(before);
    }

    @Property
    void qualityHatIsZeroWithoutReports(@ForAll @DoubleRange(min = -2, max = 2) double mean) {
        assertThat(formula.qualityHat(0, mean)).isZero();
    }

    @Property
    void heatScoresStayBetweenZeroAndHundred(
            @ForAll @Size(max = 200) List<@DoubleRange(min = 0, max = 1000) Double> values) {
        int[] ranks = Percentiles.rank(
                values.stream().mapToDouble(Double::doubleValue).toArray());

        assertThat(Arrays.stream(ranks)).allMatch(rank -> rank >= 0 && rank <= 100);
    }

    @Property
    void higherRawScoreNeverGetsLowerPercentile(
            @ForAll @Size(min = 2, max = 50) List<@IntRange(max = 100) Integer> raw) {
        double[] values = raw.stream().mapToDouble(Integer::doubleValue).toArray();
        int[] ranks = Percentiles.rank(values);

        for (int left = 0; left < values.length; left++) {
            for (int right = 0; right < values.length; right++) {
                if (values[left] > values[right]) {
                    assertThat(ranks[left]).isGreaterThanOrEqualTo(ranks[right]);
                }
            }
        }
    }

    @Provide
    Arbitrary<List<NearbyPoi>> pois() {
        return poi().list().ofMaxSize(20);
    }

    @Provide
    Arbitrary<NearbyPoi> poi() {
        return Combinators.combine(
                        Arbitraries.of(PoiCategory.class),
                        Arbitraries.doubles().between(0, 800),
                        Arbitraries.of(ProductType.class).injectNull(0.5))
                .as(NearbyPoi::new);
    }
}
