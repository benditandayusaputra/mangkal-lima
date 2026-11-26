package id.mangkal.conversation;

import id.mangkal.conversation.ScheduledConversations.Target;
import id.mangkal.jobs.MessageTemplate;
import id.mangkal.jobs.OutboxHandler;
import id.mangkal.jobs.OutboxJob;
import id.mangkal.jobs.OutboxKeys;
import id.mangkal.jobs.OutboxKind;
import id.mangkal.jobs.OutboxOutcome;
import id.mangkal.plan.PlanQueryService;
import id.mangkal.plan.PlanStatus;
import id.mangkal.plan.PlanView;
import id.mangkal.plan.PlannedStopTime;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
class ScheduledMessageHandler implements OutboxHandler {

    private final ScheduledConversations targets;
    private final ConversationMessenger messenger;
    private final TemplateFactory templates;
    private final ScheduledQuestions questions;
    private final PlanQueryService plans;

    ScheduledMessageHandler(
            ScheduledConversations targets,
            ConversationMessenger messenger,
            TemplateFactory templates,
            ScheduledQuestions questions,
            PlanQueryService plans) {
        this.targets = targets;
        this.messenger = messenger;
        this.templates = templates;
        this.questions = questions;
        this.plans = plans;
    }

    @Override
    public Set<OutboxKind> kinds() {
        return Set.of(OutboxKind.SEND_TEMPLATE, OutboxKind.ASK_REPORT, OutboxKind.ASK_DAY_OUTCOME);
    }

    @Override
    public OutboxOutcome handle(OutboxJob job) {
        Optional<Target> target = targets.targetFor(job, job.uuid(OutboxKeys.VENDOR));
        if (target.isEmpty()) {
            return OutboxOutcome.SKIPPED;
        }
        Optional<OutgoingMessage> message = switch (job.kind()) {
            case SEND_TEMPLATE -> template(job, target.get());
            case ASK_REPORT -> questions.askReport(job, target.get());
            case ASK_DAY_OUTCOME -> questions.askDayOutcome(job, target.get());
            default -> Optional.empty();
        };
        boolean isSent = message.map(
                        found -> messenger.send(target.get().conversation(), found, MessagePurpose.BUSINESS))
                .orElse(false);
        return isSent ? OutboxOutcome.DONE : OutboxOutcome.SKIPPED;
    }

    private Optional<OutgoingMessage> template(OutboxJob job, Target target) {
        MessageTemplate template = MessageTemplate.valueOf(job.required(OutboxKeys.TEMPLATE));
        if (template == MessageTemplate.LOGIN_LINK) {
            return Optional.of(templates.loginLink(target.nickname(), job.required(OutboxKeys.LINK_URL)));
        }
        Optional<PlanView> plan = activePlan(job.uuid(OutboxKeys.PLAN));
        return switch (template) {
            case MORNING_PLAN -> plan.map(found -> templates.morning(target.nickname(), found));
            case PLAN_CHANGED ->
                plan.map(found -> templates.changed(target.nickname(), found, String.valueOf(found.changeReason())));
            case MOVE_REMINDER ->
                plan.flatMap(found -> stop(job)).map(next -> templates.reminder(target.nickname(), next));
            case LOGIN_LINK -> Optional.empty();
        };
    }

    private Optional<PlanView> activePlan(UUID planId) {
        return plans.byId(planId)
                .filter(plan ->
                        plan.status() == PlanStatus.ACTIVE && !plan.stops().isEmpty());
    }

    private Optional<PlannedStopTime> stop(OutboxJob job) {
        return plans.stop(job.uuid(OutboxKeys.STOP));
    }
}
