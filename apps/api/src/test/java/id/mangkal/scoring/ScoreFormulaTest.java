package id.mangkal.scoring;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ScoreFormulaTest {

    private final ScoreFormula formula = new ScoreFormula(TestModels.parameters());

    @Test
    void EC_07_NeverReportedCellKeepsModelScore() {
        double qualityHat = formula.qualityHat(0, -1);

        double score = formula.score(new ScoreInputs(10, 1, 0, 1, 1, qualityHat));

        assertThat(qualityHat).isZero();
        assertThat(score).isEqualTo(10 * 1.0 / (1.0 + 1));
    }

    @Test
    void qualityHatShrinksTowardZeroWithFewReports() {
        assertThat(formula.qualityHat(1, 1)).isLessThan(formula.qualityHat(20, 1));
        assertThat(formula.qualityHat(5, 1)).isEqualTo(0.5);
    }

    @Test
    void EC_06_OccupancyLowersScoreForSecondVendor() {
        double alone = formula.score(new ScoreInputs(10, 0, formula.occupancy(0, 0), 1, 1, 0));
        double shared = formula.score(new ScoreInputs(10, 0, formula.occupancy(1, 0), 1, 1, 0));

        assertThat(shared).isLessThan(alone);
    }

    @Test
    void competitionFeedbackIsCappedAtThreeReports() {
        assertThat(formula.competitionFeedback(10))
                .isEqualTo(formula.competitionFeedback(3))
                .isEqualTo(1.5);
    }

    @Test
    void EC_21_FewPoisStayEstimated() {
        assertThat(formula.isSupportedByReports(10, 2)).isFalse();
        assertThat(formula.isSupportedByReports(5, 3)).isTrue();
    }
}
