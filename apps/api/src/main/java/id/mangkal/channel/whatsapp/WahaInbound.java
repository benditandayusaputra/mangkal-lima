package id.mangkal.channel.whatsapp;

import id.mangkal.channel.whatsapp.WahaEvent.Message;
import id.mangkal.conversation.ChannelKind;
import id.mangkal.conversation.InboundMessage;
import id.mangkal.conversation.InboundType;
import id.mangkal.geo.GeoPoint;
import java.time.Instant;
import java.time.ZoneOffset;
import org.jspecify.annotations.Nullable;

final class WahaInbound {

    private static final String AUDIO = "audio/";
    private static final char JID_SEPARATOR = '@';

    private WahaInbound() {}

    static InboundMessage toInbound(Message message, String senderJid) {
        GeoPoint point = pointOf(message);
        InboundType type = typeOf(message, point);
        return new InboundMessage(
                ChannelKind.WHATSAPP,
                externalId(senderJid),
                message.id(),
                type,
                type == InboundType.TEXT ? message.body() : null,
                point,
                Instant.ofEpochSecond(message.timestamp()).atOffset(ZoneOffset.UTC));
    }

    static String externalId(String jid) {
        int separator = jid.indexOf(JID_SEPARATOR);
        return "+" + (separator < 0 ? jid : jid.substring(0, separator));
    }

    private static @Nullable GeoPoint pointOf(Message message) {
        WahaEvent.Location location = message.location();
        return location == null ? null : new GeoPoint(location.latitude(), location.longitude());
    }

    private static InboundType typeOf(Message message, @Nullable GeoPoint point) {
        if (point != null) {
            return InboundType.LOCATION;
        }
        WahaEvent.Media media = message.media();
        String mimetype = media == null ? null : media.mimetype();
        boolean isVoice = message.hasMedia() && mimetype != null && mimetype.startsWith(AUDIO);
        return isVoice ? InboundType.VOICE : InboundType.TEXT;
    }
}
