package id.mangkal.report;

import id.mangkal.scoring.DayType;

record NewReport(StoredReport report, double relativeValue, double weight, boolean isFlagged, ReportSource source) {

    DayType dayType() {
        return report.dayType();
    }
}
