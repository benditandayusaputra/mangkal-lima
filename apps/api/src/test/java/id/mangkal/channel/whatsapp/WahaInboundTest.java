package id.mangkal.channel.whatsapp;

import static org.assertj.core.api.Assertions.assertThat;

import id.mangkal.conversation.InboundMessage;
import id.mangkal.conversation.InboundType;
import id.mangkal.geo.GeoPoint;
import org.junit.jupiter.api.Test;

class WahaInboundTest {

    private static final long TIMESTAMP = 1_764_036_000L;

    @Test
    void textMessageUsesResolvedPhoneAsExternalId() {
        WahaEvent.Message message = text("151792868454486@lid", "2");

        InboundMessage inbound = WahaInbound.toInbound(message, "6285904312300@c.us");

        assertThat(inbound.externalId()).isEqualTo("+6285904312300");
        assertThat(inbound.type()).isEqualTo(InboundType.TEXT);
        assertThat(inbound.payload()).isEqualTo("2");
        assertThat(inbound.providerMessageId()).isEqualTo("waha-1");
    }

    @Test
    void sharedLocationBecomesLocationMessage() {
        WahaEvent.Message message = new WahaEvent.Message(
                "waha-1",
                TIMESTAMP,
                "6285904312300@c.us",
                false,
                null,
                false,
                null,
                new WahaEvent.Location(-6.2, 106.8));

        InboundMessage inbound = WahaInbound.toInbound(message, message.from());

        assertThat(inbound.type()).isEqualTo(InboundType.LOCATION);
        assertThat(inbound.location()).isEqualTo(new GeoPoint(-6.2, 106.8));
    }

    @Test
    void audioMediaBecomesVoiceMessage() {
        WahaEvent.Message message = new WahaEvent.Message(
                "waha-1", TIMESTAMP, "6285904312300@c.us", false, null, true, new WahaEvent.Media("audio/ogg"), null);

        assertThat(WahaInbound.toInbound(message, message.from()).type()).isEqualTo(InboundType.VOICE);
    }

    @Test
    void onlyIncomingPersonalMessagesAreHandled() {
        WahaEvent.Message personal = text("6285904312300@c.us", "halo");
        WahaEvent.Message linked = text("151792868454486@lid", "halo");
        WahaEvent.Message group = text("120363000000000000@g.us", "halo");

        assertThat(new WahaEvent("message", personal).isPersonalMessage()).isTrue();
        assertThat(new WahaEvent("message", linked).isPersonalMessage()).isTrue();
        assertThat(new WahaEvent("message", group).isPersonalMessage()).isFalse();
        assertThat(new WahaEvent("message.ack", personal).isPersonalMessage()).isFalse();
    }

    private static WahaEvent.Message text(String from, String body) {
        return new WahaEvent.Message("waha-1", TIMESTAMP, from, false, body, false, null, null);
    }
}
