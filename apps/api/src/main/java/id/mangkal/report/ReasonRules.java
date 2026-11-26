package id.mangkal.report;

final class ReasonRules {

    private ReasonRules() {}

    static boolean countsForQuality(ReportReason reason) {
        return switch (reason) {
            case SEPI_ORANG, BANYAK_SAINGAN, LAINNYA -> true;
            case HUJAN, DILARANG_ATAU_PUNGUTAN, TIDAK_SAMPAI -> false;
        };
    }

    static boolean meansNotVisited(ReportReason reason) {
        return reason == ReportReason.TIDAK_SAMPAI;
    }
}
