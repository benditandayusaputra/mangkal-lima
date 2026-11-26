package id.mangkal.scoring;

import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class BaseScoreCalculator {

    private static final int TOP_COMPONENTS = 3;

    private final ScoringParameters parameters;
    private final TimeProfiles timeProfiles;
    private final ProductAffinity affinity;

    public BaseScoreCalculator(ScoringParameters parameters, TimeProfiles timeProfiles, ProductAffinity affinity) {
        this.parameters = parameters;
        this.timeProfiles = timeProfiles;
        this.affinity = affinity;
    }

    public BaseScore score(ScoreKey key, List<NearbyPoi> pois) {
        Map<PoiCategory, CategoryContribution> byCategory = new EnumMap<>(PoiCategory.class);
        double demand = 0;
        for (NearbyPoi poi : pois) {
            double contribution = demandOf(key, poi);
            if (contribution > 0) {
                demand += contribution;
                byCategory.merge(
                        poi.category(),
                        new CategoryContribution(poi.category(), contribution, 1, poi.distanceMeters()),
                        BaseScoreCalculator::combine);
            }
        }
        return new BaseScore(demand, competitors(key, pois), top(byCategory));
    }

    private double demandOf(ScoreKey key, NearbyPoi poi) {
        ScoringParameters.Demand demand = parameters.demand();
        if (poi.distanceMeters() > demand.radiusMeters()) {
            return 0;
        }
        return affinity.weight(key.product(), poi.category())
                * timeProfiles.weight(poi.category(), key.dayType(), key.hour())
                * Math.exp(-poi.distanceMeters() / demand.decayMeters());
    }

    private double competitors(ScoreKey key, List<NearbyPoi> pois) {
        ScoringParameters.Competition competition = parameters.competition();
        if (key.hour() < competition.openFromHour() || key.hour() >= competition.openToHour()) {
            return 0;
        }
        return pois.stream()
                .filter(poi -> poi.competesWith() == key.product())
                .filter(poi -> poi.distanceMeters() <= competition.radiusMeters())
                .mapToDouble(poi -> Math.exp(-poi.distanceMeters() / competition.decayMeters()))
                .sum();
    }

    private static CategoryContribution combine(CategoryContribution left, CategoryContribution right) {
        return new CategoryContribution(
                left.category(),
                left.value() + right.value(),
                left.count() + right.count(),
                Math.min(left.nearestMeters(), right.nearestMeters()));
    }

    private static List<CategoryContribution> top(Map<PoiCategory, CategoryContribution> byCategory) {
        return byCategory.values().stream()
                .sorted(Comparator.comparingDouble(CategoryContribution::value).reversed())
                .limit(TOP_COMPONENTS)
                .toList();
    }
}
