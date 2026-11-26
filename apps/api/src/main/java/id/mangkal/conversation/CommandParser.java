package id.mangkal.conversation;

import id.mangkal.report.DayOutcome;
import id.mangkal.report.ReportReason;
import id.mangkal.report.ReportValue;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.UUID;

final class CommandParser {

    private static final int PARTS = 3;

    private CommandParser() {}

    static Command parse(InboundMessage message) {
        String payload = message.payload() == null ? "" : message.payload().strip();
        return switch (message.type()) {
            case BUTTON -> button(payload);
            case LOCATION ->
                message.location() == null ? new Command.Unknown() : new Command.SharedLocation(message.location());
            case VOICE -> new Command.Voice();
            case TEXT -> payload.isEmpty() ? new Command.Unknown() : new Command.FreeText(payload);
        };
    }

    static Command button(String payload) {
        return switch (payload) {
            case ButtonIds.LISTEN -> new Command.Listen();
            case ButtonIds.DAY_OFF -> new Command.DayOff();
            case ButtonIds.SOLD_OUT -> new Command.SoldOut();
            case ButtonIds.VISIT_HERE -> new Command.VisitHere();
            default -> structured(List.of(payload.split(ButtonIds.SEPARATOR, -1)));
        };
    }

    private static Command structured(List<String> parts) {
        if (parts.size() != PARTS) {
            return new Command.Unknown();
        }
        try {
            return switch (parts.get(0)) {
                case ButtonIds.REPORT ->
                    new Command.Report(
                            UUID.fromString(parts.get(1)), ReportValue.fromScore(Integer.parseInt(parts.get(2))));
                case ButtonIds.REASON -> reason(UUID.fromString(parts.get(1)), parts.get(2));
                case ButtonIds.DAY ->
                    new Command.Outcome(LocalDate.parse(parts.get(1)), DayOutcome.valueOf(parts.get(2)));
                default -> new Command.Unknown();
            };
        } catch (IllegalArgumentException | DateTimeParseException exception) {
            return new Command.Unknown();
        }
    }

    private static Command reason(UUID reportId, String code) {
        return ButtonIds.MORE.equals(code)
                ? new Command.MoreReasons(reportId)
                : new Command.Reason(reportId, ReportReason.valueOf(code));
    }
}
