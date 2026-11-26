package id.mangkal.conversation;

import id.mangkal.geo.H3Grid;
import id.mangkal.report.HistoryService;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
class VisitReplies {

    private final HistoryService history;
    private final H3Grid grid;
    private final ChatTexts texts;
    private final CommonButtons buttons;

    VisitReplies(HistoryService history, H3Grid grid, ChatTexts texts, CommonButtons buttons) {
        this.history = history;
        this.grid = grid;
        this.texts = texts;
        this.buttons = buttons;
    }

    Reply askVisit(Turn turn, Command.SharedLocation command) {
        long cell = grid.cellOf(command.location());
        return Reply.of(
                turn.context().withPendingVisit(cell),
                new OutgoingMessage.Buttons(
                        texts.text("chat.visitAsk", turn.nickname()), List.of(buttons.visitHere())));
    }

    Reply visitHere(Turn turn) {
        Long cell = turn.context().pendingVisitCell();
        if (cell == null) {
            return Reply.of(
                    turn.context(), new OutgoingMessage.LocationRequest(texts.text("chat.visitAsk", turn.nickname())));
        }
        history.recordVisitInCell(turn.vendorId(), cell);
        return Reply.of(
                turn.context().clearVisit(), new OutgoingMessage.Text(texts.text("chat.visitSaved", turn.nickname())));
    }

    Reply dayOutcome(Turn turn, Command.Outcome command) {
        history.recordDayOutcome(turn.vendorId(), command.date(), command.outcome(), turn.source());
        return Reply.of(turn.context(), new OutgoingMessage.Text(texts.text("chat.dayOutcomeThanks", turn.nickname())));
    }
}
