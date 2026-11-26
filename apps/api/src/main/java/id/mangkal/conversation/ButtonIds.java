package id.mangkal.conversation;

import id.mangkal.report.DayOutcome;
import id.mangkal.report.ReportReason;
import id.mangkal.report.ReportValue;
import java.time.LocalDate;
import java.util.UUID;

public final class ButtonIds {

    public static final String LISTEN = "LISTEN";
    public static final String DAY_OFF = "DAY_OFF";
    public static final String SOLD_OUT = "SOLD_OUT";
    public static final String VISIT_HERE = "VISIT_HERE";
    static final String REPORT = "REPORT";
    static final String REASON = "REASON";
    static final String DAY = "DAY";
    static final String MORE = "MORE";
    static final String SEPARATOR = ":";

    private ButtonIds() {}

    static String report(UUID stopId, ReportValue value) {
        return REPORT + SEPARATOR + stopId + SEPARATOR + value.score();
    }

    static String reason(UUID reportId, ReportReason reason) {
        return REASON + SEPARATOR + reportId + SEPARATOR + reason.name();
    }

    static String moreReasons(UUID reportId) {
        return REASON + SEPARATOR + reportId + SEPARATOR + MORE;
    }

    static String dayOutcome(LocalDate date, DayOutcome outcome) {
        return DAY + SEPARATOR + date + SEPARATOR + outcome.name();
    }
}
