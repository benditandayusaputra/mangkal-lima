package id.mangkal.scoring;

public final class ReportWeighting {

    private final ScoringParameters.Quality parameters;

    public ReportWeighting(ScoringParameters.Quality parameters) {
        this.parameters = parameters;
    }

    public double relativeValue(int value, double vendorBaseline) {
        return value - vendorBaseline;
    }

    public double weight(int earlierReportsThisWeek, boolean isOutlier) {
        if (isOutlier || earlierReportsThisWeek >= parameters.weeklyReportCap()) {
            return 0;
        }
        return 1;
    }

    public boolean isOutlier(double relativeValue, double cellMedian, int cellReports) {
        return cellReports >= parameters.outlierMinReports()
                && Math.abs(relativeValue - cellMedian) > parameters.outlierThreshold();
    }

    public double updatedBaseline(double baseline, int previousReports, int value) {
        return (baseline * previousReports + value) / (previousReports + 1);
    }
}
