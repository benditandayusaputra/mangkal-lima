package id.mangkal.scoring;

public record ScoringParameters(
        Demand demand, Competition competition, Quality quality, Weather weather, Actions actions) {

    public record Demand(double decayMeters, double radiusMeters, double attraction) {}

    public record Competition(
            double radiusMeters,
            double decayMeters,
            int openFromHour,
            int openToHour,
            double neighborOccupancyWeight,
            int feedbackCap,
            double feedbackWeight) {}

    public record Quality(
            double beta,
            double kappa,
            int weeklyReportCap,
            double outlierThreshold,
            int outlierMinReports,
            int confidenceMinReports,
            int confidenceMinPois) {}

    public record Weather(
            double heavyRainProbability,
            double heavyRainMillimeters,
            double lightRainProbability,
            double heavyRainMultiplier,
            double lightRainMultiplier,
            double shelteredHeavyRainMultiplier,
            double shelteredLightRainMultiplier) {}

    public record Actions(double priorityPenalty, double flaggedCompetitors) {}
}
