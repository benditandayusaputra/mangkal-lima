package id.mangkal.scoring;

public final class ScoreFormula {

    private final ScoringParameters parameters;

    public ScoreFormula(ScoringParameters parameters) {
        this.parameters = parameters;
    }

    public double score(ScoreInputs inputs) {
        double attraction = parameters.demand().attraction();
        double share = attraction * inputs.demand() / (attraction + inputs.competitors() + inputs.occupancy());
        double quality = 1 + parameters.quality().beta() * inputs.qualityHat();
        return Math.max(0, share * inputs.weatherMultiplier() * inputs.eventMultiplier() * quality);
    }

    public double qualityHat(int reportCount, double meanRelative) {
        if (reportCount <= 0) {
            return 0;
        }
        return reportCount * meanRelative / (reportCount + parameters.quality().kappa());
    }

    public double occupancy(int sameCellVendors, int neighborCellVendors) {
        return sameCellVendors + parameters.competition().neighborOccupancyWeight() * neighborCellVendors;
    }

    public double competitionFeedback(int reports) {
        ScoringParameters.Competition competition = parameters.competition();
        return Math.min(reports, competition.feedbackCap()) * competition.feedbackWeight();
    }

    public boolean isSupportedByReports(int reportCount, int poiCount) {
        ScoringParameters.Quality quality = parameters.quality();
        return reportCount >= quality.confidenceMinReports() && poiCount >= quality.confidenceMinPois();
    }
}
