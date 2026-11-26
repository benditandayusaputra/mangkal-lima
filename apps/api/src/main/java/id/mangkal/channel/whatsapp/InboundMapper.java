package id.mangkal.channel.whatsapp;

import id.mangkal.channel.whatsapp.WebhookPayload.Message;
import id.mangkal.conversation.ChannelKind;
import id.mangkal.conversation.InboundMessage;
import id.mangkal.conversation.InboundType;
import id.mangkal.geo.GeoPoint;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.jspecify.annotations.Nullable;

final class InboundMapper {

    private InboundMapper() {}

    static InboundMessage toInbound(Message message) {
        return switch (message.type()) {
            case "interactive", "button" -> inbound(message, InboundType.BUTTON, buttonPayload(message));
            case "location" ->
                new InboundMessage(
                        ChannelKind.WHATSAPP,
                        externalId(message),
                        message.id(),
                        InboundType.LOCATION,
                        null,
                        location(message),
                        receivedAt(message));
            case "audio", "voice" -> inbound(message, InboundType.VOICE, null);
            default ->
                inbound(
                        message,
                        InboundType.TEXT,
                        message.text() == null ? null : message.text().body());
        };
    }

    private static InboundMessage inbound(Message message, InboundType type, @Nullable String payload) {
        return new InboundMessage(
                ChannelKind.WHATSAPP, externalId(message), message.id(), type, payload, null, receivedAt(message));
    }

    private static String externalId(Message message) {
        return "+" + message.from();
    }

    private static OffsetDateTime receivedAt(Message message) {
        return Instant.ofEpochSecond(Long.parseLong(message.timestamp())).atOffset(ZoneOffset.UTC);
    }

    private static @Nullable String buttonPayload(Message message) {
        if (message.button() != null) {
            return message.button().payload();
        }
        WebhookPayload.Interactive interactive = message.interactive();
        return interactive == null || interactive.buttonReply() == null
                ? null
                : interactive.buttonReply().id();
    }

    private static @Nullable GeoPoint location(Message message) {
        WebhookPayload.Location location = message.location();
        return location == null ? null : new GeoPoint(location.latitude(), location.longitude());
    }
}
