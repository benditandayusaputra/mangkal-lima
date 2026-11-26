package id.mangkal.scoring;

import java.util.List;

public record ReasonContext(
        DayType dayType,
        int hour,
        List<CategoryContribution> components,
        int competitorCount,
        boolean isBackedByPositiveReports,
        boolean isShelteredFromRain) {

    public ReasonContext {
        components = List.copyOf(components);
    }
}
