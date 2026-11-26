package id.mangkal.conversation;

import id.mangkal.common.Jakarta;
import id.mangkal.conversation.ScheduledConversations.Target;
import id.mangkal.jobs.OutboxJob;
import id.mangkal.jobs.OutboxKeys;
import id.mangkal.plan.PlanQueryService;
import id.mangkal.plan.PlanStatus;
import id.mangkal.plan.PlanStopView;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
class ScheduledQuestions {

    private final PlanQueryService plans;
    private final ConversationMessenger messenger;
    private final ChatTexts texts;
    private final CommonButtons buttons;
    private final DayOutcomeLookup outcomes;
    private final Clock clock;

    ScheduledQuestions(
            PlanQueryService plans,
            ConversationMessenger messenger,
            ChatTexts texts,
            CommonButtons buttons,
            DayOutcomeLookup outcomes,
            Clock clock) {
        this.plans = plans;
        this.messenger = messenger;
        this.texts = texts;
        this.buttons = buttons;
        this.outcomes = outcomes;
        this.clock = clock;
    }

    Optional<OutgoingMessage> askReport(OutboxJob job, Target target) {
        if (!messenger.isWindowOpen(target.conversation(), Jakarta.now(clock))) {
            return Optional.empty();
        }
        UUID stopId = job.uuid(OutboxKeys.STOP);
        return plans.byId(job.uuid(OutboxKeys.PLAN))
                .filter(plan -> plan.status() == PlanStatus.ACTIVE)
                .flatMap(plan -> plan.stops().stream()
                        .filter(stop -> stop.id().equals(stopId))
                        .findFirst())
                .filter(stop -> stop.reported() == null)
                .map(stop -> question(target, stop));
    }

    Optional<OutgoingMessage> askDayOutcome(OutboxJob job, Target target) {
        LocalDate date = LocalDate.parse(job.required(OutboxKeys.DATE));
        UUID vendorId = job.uuid(OutboxKeys.VENDOR);
        if (!messenger.isWindowOpen(target.conversation(), Jakarta.now(clock)) || outcomes.exists(vendorId, date)) {
            return Optional.empty();
        }
        return Optional.of(new OutgoingMessage.Buttons(texts.text("chat.dayOutcomeAsk"), buttons.dayOutcome(date)));
    }

    private OutgoingMessage question(Target target, PlanStopView stop) {
        return new OutgoingMessage.Buttons(
                texts.text("chat.askReport", stop.label(), target.nickname()), buttons.report(stop.id()));
    }
}
