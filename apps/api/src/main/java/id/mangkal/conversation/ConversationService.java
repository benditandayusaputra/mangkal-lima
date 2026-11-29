package id.mangkal.conversation;

import id.mangkal.common.MangkalProperties;
import id.mangkal.conversation.ConversationFlow.Step;
import id.mangkal.conversation.VendorDirectory.Contact;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

@Service
public class ConversationService {

    private final ConversationRepository conversations;
    private final VendorDirectory vendors;
    private final ConversationMessenger messenger;
    private final Replies replies;
    private final ChatTexts texts;
    private final JsonMapper json;
    private final MangkalProperties properties;

    ConversationService(
            ConversationRepository conversations,
            VendorDirectory vendors,
            ConversationMessenger messenger,
            Replies replies,
            ChatTexts texts,
            JsonMapper json,
            MangkalProperties properties) {
        this.conversations = conversations;
        this.vendors = vendors;
        this.messenger = messenger;
        this.replies = replies;
        this.texts = texts;
        this.json = json;
        this.properties = properties;
    }

    public void handle(InboundMessage inbound) {
        ConversationRef conversation = resolve(inbound);
        if (!conversations.recordInbound(
                conversation.id(), inbound.providerMessageId(), inbound.type().name(), body(inbound))) {
            return;
        }
        conversations.touchInbound(conversation.id(), inbound.receivedAt());
        ConversationRef current = conversations
                .find(conversation.channel(), conversation.externalId())
                .orElseThrow();
        Command command = CommandParser.parse(interpret(current, inbound));
        Optional<Contact> contact = Optional.ofNullable(current.vendorId()).flatMap(vendors::contact);
        Step step = ConversationFlow.decide(current.state(), command, contact.isPresent());
        Reply reply = contact.map(found -> replyFor(
                        step, new Turn(current, vendorIdOf(current), found.nickname(), command, inbound.receivedAt())))
                .orElseGet(() -> registrationHelp(current));
        ConversationRef updated = current.withState(step.next(), reply.context());
        conversations.save(updated);
        messenger.sendAll(updated, reply.messages(), MessagePurpose.REPLY);
    }

    public ConversationRef openFor(ChannelKind channel, String externalId, @Nullable UUID vendorId) {
        return conversations
                .find(channel, externalId)
                .orElseGet(() -> conversations.create(
                        channel,
                        externalId,
                        vendorId,
                        vendorId == null ? ConversationState.NEW : ConversationState.ACTIVE));
    }

    public void touch(UUID conversationId, OffsetDateTime at) {
        conversations.touchInbound(conversationId, at);
    }

    public void updateDeliveryStatus(String providerMessageId, String status) {
        conversations.updateStatus(providerMessageId, status);
    }

    private InboundMessage interpret(ConversationRef conversation, InboundMessage inbound) {
        String payload = inbound.payload();
        if (inbound.type() != InboundType.TEXT || payload == null) {
            return inbound;
        }
        return NumberedChoices.resolve(payload, conversations.lastOfferedButtons(conversation.id()))
                .map(buttonId -> new InboundMessage(
                        inbound.channel(),
                        inbound.externalId(),
                        inbound.providerMessageId(),
                        InboundType.BUTTON,
                        buttonId,
                        null,
                        inbound.receivedAt()))
                .orElse(inbound);
    }

    private Reply replyFor(Step step, Turn turn) {
        return switch (step.outcome()) {
            case GREET -> replies.plans().greet(turn);
            case HANDLE -> turn.command().reply(replies, turn);
            case REGISTRATION_HELP -> registrationHelp(turn.conversation());
        };
    }

    private Reply registrationHelp(ConversationRef conversation) {
        String link = properties.appBaseUrl() + "/daftar";
        return Reply.of(conversation.context(), new OutgoingMessage.Text(texts.text("chat.unregistered", link)));
    }

    private ConversationRef resolve(InboundMessage inbound) {
        ConversationRef conversation = openFor(inbound.channel(), inbound.externalId(), phoneVendor(inbound));
        if (conversation.vendorId() != null) {
            return conversation;
        }
        UUID vendorId = phoneVendor(inbound);
        if (vendorId == null) {
            return conversation;
        }
        ConversationRef linked = new ConversationRef(
                conversation.id(),
                conversation.channel(),
                conversation.externalId(),
                vendorId,
                conversation.state(),
                conversation.context(),
                conversation.lastInboundAt());
        conversations.save(linked);
        return linked;
    }

    private @Nullable UUID phoneVendor(InboundMessage inbound) {
        if (inbound.channel() != ChannelKind.WHATSAPP) {
            return null;
        }
        return vendors.byPhone(inbound.externalId()).orElse(null);
    }

    private static UUID vendorIdOf(ConversationRef conversation) {
        UUID vendorId = conversation.vendorId();
        if (vendorId == null) {
            throw new IllegalStateException("Conversation has no vendor");
        }
        return vendorId;
    }

    private String body(InboundMessage inbound) {
        Map<String, Object> body = new HashMap<>();
        body.put("type", inbound.type().name());
        body.put("payload", inbound.payload() == null ? "" : inbound.payload());
        return json.writeValueAsString(body);
    }
}
