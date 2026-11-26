package id.mangkal.conversation;

import id.mangkal.common.ApiException;
import id.mangkal.common.ErrorCode;
import id.mangkal.report.ReportReason;
import id.mangkal.report.ReportService;
import id.mangkal.report.ReportValue;
import id.mangkal.report.ReportView;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

@Component
class ReportReplies {

    private static final Duration NOTE_WINDOW = Duration.ofMinutes(10);
    private static final int NOTE_LIMIT = 280;

    private final ReportService reports;
    private final ChatTexts texts;
    private final CommonButtons buttons;
    private final PlanReplies plans;

    ReportReplies(ReportService reports, ChatTexts texts, CommonButtons buttons, PlanReplies plans) {
        this.reports = reports;
        this.texts = texts;
        this.buttons = buttons;
        this.plans = plans;
    }

    Reply report(Turn turn, Command.Report command) {
        ReportView report = reports.submit(turn.vendorId(), command.stopId(), command.value(), turn.source());
        OutgoingMessage thanks = new OutgoingMessage.Text(texts.text("chat.reportThanks", turn.nickname()));
        if (report.value() != ReportValue.SEPI || report.reason() != null) {
            return Reply.of(turn.context(), thanks);
        }
        return Reply.of(
                turn.context().askedReason(report.id(), turn.now()),
                new OutgoingMessage.Buttons(
                        texts.text("chat.askReason", turn.nickname()), buttons.firstReasons(report.id())));
    }

    Reply moreReasons(Turn turn, Command.MoreReasons command) {
        return Reply.of(
                turn.context().askedReason(command.reportId(), turn.now()),
                new OutgoingMessage.Buttons(
                        texts.text("chat.moreReasons", turn.nickname()), buttons.moreReasons(command.reportId())));
    }

    Reply reason(Turn turn, Command.Reason command) {
        return saveReason(turn, command.reportId(), command.reason(), null);
    }

    Reply noteOrHelp(Turn turn) {
        UUID reportId = turn.context().reasonReportId();
        OffsetDateTime askedAt = turn.context().reasonAskedAt();
        if (reportId == null || askedAt == null || askedAt.plus(NOTE_WINDOW).isBefore(turn.now())) {
            return plans.help(turn);
        }
        String note = turn.command() instanceof Command.FreeText text ? truncate(text.text()) : null;
        return saveReason(turn, reportId, ReportReason.LAINNYA, note);
    }

    private Reply saveReason(Turn turn, UUID reportId, ReportReason reason, @Nullable String note) {
        try {
            reports.addReason(turn.vendorId(), reportId, reason, note);
            return Reply.of(
                    turn.context().clearReason(),
                    new OutgoingMessage.Text(texts.text("chat.reasonThanks", turn.nickname())));
        } catch (ApiException exception) {
            if (exception.code() != ErrorCode.REASON_WINDOW_CLOSED) {
                throw exception;
            }
            return Reply.of(
                    turn.context().clearReason(),
                    new OutgoingMessage.Text(texts.text("chat.reasonClosed", turn.nickname())));
        }
    }

    private static String truncate(String text) {
        return text.length() <= NOTE_LIMIT ? text : text.substring(0, NOTE_LIMIT);
    }
}
