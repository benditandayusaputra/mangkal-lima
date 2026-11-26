package id.mangkal.scoring;

import java.util.EnumMap;
import java.util.Map;

final class TestModels {

    private TestModels() {}

    static ScoringParameters parameters() {
        return new ScoringParameters(
                new ScoringParameters.Demand(200, 600, 1.0),
                new ScoringParameters.Competition(300, 150, 7, 21, 0.5, 3, 0.5),
                new ScoringParameters.Quality(0.5, 5, 3, 1.5, 5, 5, 3),
                new ScoringParameters.Weather(60, 1.0, 30, 0.55, 0.85, 0.9, 1.0),
                new ScoringParameters.Actions(0.7, 2));
    }

    static TimeProfiles flatProfiles() {
        TimeProfiles.Builder builder = TimeProfiles.builder(0.05);
        for (PoiCategory category : PoiCategory.values()) {
            for (DayType dayType : DayType.values()) {
                builder.window(category, dayType, TimeProfiles.HourWindow.allDay(1.0));
            }
        }
        return builder.build();
    }

    static ProductAffinity uniformAffinity() {
        Map<ProductType, Map<PoiCategory, Double>> table = new EnumMap<>(ProductType.class);
        for (ProductType product : ProductType.values()) {
            Map<PoiCategory, Double> row = new EnumMap<>(PoiCategory.class);
            for (PoiCategory category : PoiCategory.values()) {
                row.put(category, 1.0);
            }
            table.put(product, row);
        }
        return new ProductAffinity(table);
    }

    static BaseScoreCalculator calculator() {
        return new BaseScoreCalculator(parameters(), flatProfiles(), uniformAffinity());
    }
}
