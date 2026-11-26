package id.mangkal.scoring;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class ReasonAndWeightTest {

    private final ReasonBuilder reasons = new ReasonBuilder();
    private final ReportWeighting weighting =
            new ReportWeighting(TestModels.parameters().quality());
    private final WeatherMultiplier weather =
            new WeatherMultiplier(TestModels.parameters().weather());

    @Test
    void EC_21_NoComponentsMeansNoInventedReasons() {
        List<Reason> built = reasons.build(new ReasonContext(DayType.WEEKDAY, 12, List.of(), 0, false, false));

        assertThat(built).isEmpty();
    }

    @Test
    void officeAtLunchBecomesOfficeBreakReason() {
        CategoryContribution office = new CategoryContribution(PoiCategory.KANTOR, 3, 4, 120);

        List<Reason> built = reasons.build(new ReasonContext(DayType.WEEKDAY, 12, List.of(office), 1, false, false));

        assertThat(built).first().extracting(Reason::kind).isEqualTo(ReasonKind.OFFICE_BREAK);
        assertThat(built).hasSizeLessThanOrEqualTo(2);
    }

    @Test
    void EC_08_FourthReportInAWeekWeighsNothing() {
        assertThat(weighting.weight(2, false)).isEqualTo(1);
        assertThat(weighting.weight(3, false)).isZero();
    }

    @Test
    void outlierNeedsEnoughReportsInCell() {
        assertThat(weighting.isOutlier(-2, 0.5, 4)).isFalse();
        assertThat(weighting.isOutlier(-2, 0.5, 5)).isTrue();
    }

    @Test
    void EC_14_UnknownWeatherKeepsMultiplierNeutral() {
        assertThat(weather.of(WeatherForecast.unknown(), false)).isEqualTo(1);
    }

    @Test
    void heavyRainHurtsOpenSpotsMoreThanShelteredOnes() {
        WeatherForecast storm = new WeatherForecast(80, 3);

        assertThat(weather.of(storm, false)).isEqualTo(0.55);
        assertThat(weather.of(storm, true)).isEqualTo(0.9);
    }

    @Test
    void EC_20_HolidayOnWeekdayIsHolidayDayType() {
        assertThat(DayTypes.of(LocalDate.of(2026, 12, 25), true, false)).isEqualTo(DayType.HOLIDAY);
    }
}
