package id.mangkal.conversation;

import id.mangkal.common.Jakarta;
import id.mangkal.conversation.ConversationRepository.OutboundRecord;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class ConversationMessenger {

    private static final Logger LOG = LoggerFactory.getLogger(ConversationMessenger.class);
    private static final Duration SESSION_WINDOW = Duration.ofHours(24);
    private static final int DAILY_BUSINESS_LIMIT = 6;

    private final Map<ChannelKind, MessagingChannel> channels = new EnumMap<>(ChannelKind.class);
    private final ConversationRepository conversations;
    private final JsonMapper json;
    private final Clock clock;

    ConversationMessenger(
            List<MessagingChannel> channels, ConversationRepository conversations, JsonMapper json, Clock clock) {
        channels.forEach(channel -> this.channels.put(channel.kind(), channel));
        this.conversations = conversations;
        this.json = json;
        this.clock = clock;
    }

    public boolean isWindowOpen(ConversationRef conversation, OffsetDateTime now) {
        OffsetDateTime lastInbound = conversation.lastInboundAt();
        return lastInbound != null && lastInbound.plus(SESSION_WINDOW).isAfter(now);
    }

    public boolean hasBusinessQuota(ConversationRef conversation) {
        OffsetDateTime startOfDay = Jakarta.at(Jakarta.today(clock), LocalTime.MIDNIGHT);
        return conversations.businessMessagesSince(conversation.id(), startOfDay) < DAILY_BUSINESS_LIMIT;
    }

    public boolean send(ConversationRef conversation, OutgoingMessage message, MessagePurpose purpose) {
        OffsetDateTime now = Jakarta.now(clock);
        if (purpose == MessagePurpose.BUSINESS && !hasBusinessQuota(conversation)) {
            LOG.info("Daily business message limit reached for conversation {}", conversation.id());
            return false;
        }
        if (!(message instanceof OutgoingMessage.Template) && !isWindowOpen(conversation, now)) {
            LOG.info("Session window closed for conversation {}", conversation.id());
            return false;
        }
        MessagingChannel channel = channels.get(conversation.channel());
        if (channel == null || !channel.isAvailable()) {
            LOG.warn("Channel {} is not available", conversation.channel());
            return false;
        }
        Optional<String> providerId = channel.deliver(conversation, message);
        conversations.recordOutbound(
                conversation.id(),
                new OutboundRecord(
                        providerId.orElse(null),
                        message.toChat().kind().name(),
                        body(message, purpose),
                        "SENT",
                        null,
                        now));
        return true;
    }

    public void sendAll(ConversationRef conversation, List<OutgoingMessage> messages, MessagePurpose purpose) {
        messages.forEach(message -> send(conversation, message, purpose));
    }

    private String body(OutgoingMessage message, MessagePurpose purpose) {
        return json.writeValueAsString(Map.of("message", message.toChat(), "purpose", purpose.name()));
    }
}
