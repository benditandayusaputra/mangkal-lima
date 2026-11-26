package id.mangkal.scoring;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

public final class TimeProfiles {

    public static final int HOURS_PER_DAY = 24;

    private final Map<PoiCategory, Map<DayType, double[]>> weights;

    private TimeProfiles(Map<PoiCategory, Map<DayType, double[]>> weights) {
        this.weights = weights;
    }

    public static Builder builder(double outsideWindow) {
        return new Builder(outsideWindow);
    }

    public double weight(PoiCategory category, DayType dayType, int hour) {
        return hoursOf(weights, category, dayType)[hour];
    }

    private static double[] hoursOf(
            Map<PoiCategory, Map<DayType, double[]>> weights, PoiCategory category, DayType dayType) {
        return Objects.requireNonNull(
                Objects.requireNonNull(weights.get(category)).get(dayType));
    }

    public static final class Builder {

        private final Map<PoiCategory, Map<DayType, double[]>> weights = new EnumMap<>(PoiCategory.class);

        private Builder(double outsideWindow) {
            for (PoiCategory category : PoiCategory.values()) {
                Map<DayType, double[]> byDay = new EnumMap<>(DayType.class);
                for (DayType dayType : DayType.values()) {
                    double[] hours = new double[HOURS_PER_DAY];
                    Arrays.fill(hours, outsideWindow);
                    byDay.put(dayType, hours);
                }
                weights.put(category, byDay);
            }
        }

        public Builder window(PoiCategory category, DayType dayType, HourWindow window) {
            Arrays.fill(hoursOf(weights, category, dayType), window.fromHour(), window.toHour(), window.weight());
            return this;
        }

        public TimeProfiles build() {
            Map<PoiCategory, Map<DayType, double[]>> copy = new EnumMap<>(PoiCategory.class);
            weights.forEach((category, byDay) -> {
                Map<DayType, double[]> dayCopy = new EnumMap<>(DayType.class);
                byDay.forEach((dayType, hours) -> dayCopy.put(dayType, hours.clone()));
                copy.put(category, dayCopy);
            });
            return new TimeProfiles(copy);
        }
    }

    public record HourWindow(int fromHour, int toHour, double weight) {

        public HourWindow {
            if (fromHour < 0 || toHour > HOURS_PER_DAY || fromHour >= toHour) {
                throw new IllegalArgumentException("Hour window must satisfy 0 <= from < to <= 24");
            }
        }

        public static HourWindow allDay(double weight) {
            return new HourWindow(0, HOURS_PER_DAY, weight);
        }
    }
}
