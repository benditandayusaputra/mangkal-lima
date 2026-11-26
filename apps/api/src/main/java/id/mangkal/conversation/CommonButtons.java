package id.mangkal.conversation;

import id.mangkal.report.DayOutcome;
import id.mangkal.report.ReportReason;
import id.mangkal.report.ReportValue;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
class CommonButtons {

    private final ChatTexts texts;

    CommonButtons(ChatTexts texts) {
        this.texts = texts;
    }

    ChatButton listen() {
        return texts.button(ButtonIds.LISTEN, "button.LISTEN");
    }

    ChatButton dayOff() {
        return texts.button(ButtonIds.DAY_OFF, "button.DAY_OFF");
    }

    ChatButton soldOut() {
        return texts.button(ButtonIds.SOLD_OUT, "button.SOLD_OUT");
    }

    List<ChatButton> help() {
        return List.of(listen(), soldOut(), dayOff());
    }

    List<ChatButton> report(UUID stopId) {
        return Arrays.stream(ReportValue.values())
                .map(value -> texts.button(ButtonIds.report(stopId, value), "button.value." + value.name()))
                .toList();
    }

    List<ChatButton> firstReasons(UUID reportId) {
        return List.of(
                reason(reportId, ReportReason.SEPI_ORANG),
                reason(reportId, ReportReason.BANYAK_SAINGAN),
                texts.button(ButtonIds.moreReasons(reportId), "button.reason.MORE"));
    }

    List<ChatButton> moreReasons(UUID reportId) {
        return List.of(
                reason(reportId, ReportReason.HUJAN),
                reason(reportId, ReportReason.DILARANG_ATAU_PUNGUTAN),
                reason(reportId, ReportReason.TIDAK_SAMPAI));
    }

    List<ChatButton> dayOutcome(LocalDate date) {
        return Arrays.stream(DayOutcome.values())
                .map(outcome -> texts.button(ButtonIds.dayOutcome(date, outcome), "button.outcome." + outcome.name()))
                .toList();
    }

    ChatButton visitHere() {
        return texts.button(ButtonIds.VISIT_HERE, "button.VISIT_HERE");
    }

    private ChatButton reason(UUID reportId, ReportReason reason) {
        return texts.button(ButtonIds.reason(reportId, reason), "button.reason." + reason.name());
    }
}
