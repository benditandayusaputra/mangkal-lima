package id.mangkal.conversation;

import id.mangkal.common.Jakarta;
import id.mangkal.geo.GeoPoint;
import id.mangkal.jobs.MessageTemplate;
import id.mangkal.plan.PlanStopView;
import id.mangkal.plan.PlanView;
import id.mangkal.plan.PlannedStopTime;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

@Component
class TemplateFactory {

    private final ChatTexts texts;
    private final CommonButtons buttons;

    TemplateFactory(ChatTexts texts, CommonButtons buttons) {
        this.texts = texts;
        this.buttons = buttons;
    }

    OutgoingMessage.Template morning(String nickname, PlanView plan) {
        PlanStopView first = plan.stops().get(0);
        List<String> parameters = List.of(
                nickname,
                first.label(),
                spoken(first.start()),
                spoken(first.end()),
                Integer.toString(plan.stops().size()));
        return build(
                MessageTemplate.MORNING_PLAN, parameters, location(first), List.of(buttons.listen(), buttons.dayOff()));
    }

    OutgoingMessage.Template reminder(String nickname, PlannedStopTime next) {
        List<String> parameters = List.of(nickname, next.label(), spoken(Jakarta.clockTime(next.startsAt())));
        return build(
                MessageTemplate.MOVE_REMINDER,
                parameters,
                location(next),
                List.of(buttons.listen(), buttons.soldOut()));
    }

    OutgoingMessage.Template changed(String nickname, PlanView plan, String reason) {
        PlanStopView next = plan.stops().get(0);
        List<String> parameters = List.of(nickname, reason, next.label(), spoken(next.start()));
        return build(MessageTemplate.PLAN_CHANGED, parameters, location(next), List.of(buttons.listen()));
    }

    static String spoken(String clockTime) {
        return clockTime.replace(':', '.');
    }

    OutgoingMessage.Template loginLink(String nickname, String token) {
        return new OutgoingMessage.Template(
                MessageTemplate.LOGIN_LINK,
                List.of(nickname),
                texts.text("template." + MessageTemplate.LOGIN_LINK.name(), nickname),
                null,
                List.of(),
                token);
    }

    private OutgoingMessage.Template build(
            MessageTemplate template,
            List<String> parameters,
            OutgoingMessage.@Nullable Location header,
            List<ChatButton> quickReplies) {
        String rendered = texts.text("template." + template.name(), parameters.toArray());
        return new OutgoingMessage.Template(template, parameters, rendered, header, quickReplies, null);
    }

    private static OutgoingMessage.Location location(PlanStopView stop) {
        return new OutgoingMessage.Location(new GeoPoint(stop.lat(), stop.lng()), stop.label());
    }

    private static OutgoingMessage.Location location(PlannedStopTime stop) {
        return new OutgoingMessage.Location(stop.location(), stop.label());
    }
}
