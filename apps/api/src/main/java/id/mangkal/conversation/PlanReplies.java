package id.mangkal.conversation;

import id.mangkal.plan.DayResult;
import id.mangkal.plan.PlanQueryService;
import id.mangkal.plan.PlanService;
import id.mangkal.voice.AudioService;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
class PlanReplies {

    private final PlanService plans;
    private final PlanQueryService planQueries;
    private final AudioService audio;
    private final ChatTexts texts;
    private final CommonButtons buttons;

    PlanReplies(
            PlanService plans,
            PlanQueryService planQueries,
            AudioService audio,
            ChatTexts texts,
            CommonButtons buttons) {
        this.plans = plans;
        this.planQueries = planQueries;
        this.audio = audio;
        this.texts = texts;
        this.buttons = buttons;
    }

    Reply listen(Turn turn) {
        Optional<UUID> planId = planQueries.activePlanId(turn.vendorId(), plans.currentDate(turn.vendorId()));
        if (planId.isEmpty()) {
            return Reply.of(turn.context(), new OutgoingMessage.Text(texts.text("chat.noPlan", turn.nickname())));
        }
        OutgoingMessage again = new OutgoingMessage.Buttons(texts.text("chat.listenAgain"), List.of(buttons.listen()));
        return audio.linkFor(planId.get())
                .map(link -> Reply.of(
                        turn.context(), new OutgoingMessage.Audio(planId.get(), link.url(), link.durationMs()), again))
                .orElseGet(() ->
                        Reply.of(turn.context(), new OutgoingMessage.Text(audio.textScript(planId.get())), again));
    }

    Reply dayOff(Turn turn) {
        return confirm(turn, plans.dayOff(turn.vendorId()), "chat.dayOff");
    }

    Reply soldOut(Turn turn) {
        return confirm(turn, plans.soldOut(turn.vendorId()), "chat.soldOut");
    }

    Reply greet(Turn turn) {
        return Reply.of(
                turn.context(),
                new OutgoingMessage.Buttons(texts.text("chat.greeting", turn.nickname()), List.of(buttons.listen())));
    }

    Reply help(Turn turn) {
        return Reply.of(
                turn.context(), new OutgoingMessage.Buttons(texts.text("chat.help", turn.nickname()), buttons.help()));
    }

    private Reply confirm(Turn turn, DayResult result, String key) {
        if (!result.isChanged()) {
            return Reply.of(turn.context());
        }
        return Reply.of(turn.context(), new OutgoingMessage.Text(texts.text(key, turn.nickname())));
    }
}
