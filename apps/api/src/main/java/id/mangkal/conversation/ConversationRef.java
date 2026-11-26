package id.mangkal.conversation;

import java.time.OffsetDateTime;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

public record ConversationRef(
        UUID id,
        ChannelKind channel,
        String externalId,
        @Nullable UUID vendorId,
        ConversationState state,
        ConversationContext context,
        @Nullable OffsetDateTime lastInboundAt) {

    public ConversationRef withState(ConversationState next, ConversationContext nextContext) {
        return new ConversationRef(id, channel, externalId, vendorId, next, nextContext, lastInboundAt);
    }
}
