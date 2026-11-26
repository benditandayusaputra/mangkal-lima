package id.mangkal.conversation;

import id.mangkal.geo.GeoPoint;
import java.time.OffsetDateTime;
import org.jspecify.annotations.Nullable;

public record InboundMessage(
        ChannelKind channel,
        String externalId,
        @Nullable String providerMessageId,
        InboundType type,
        @Nullable String payload,
        @Nullable GeoPoint location,
        OffsetDateTime receivedAt) {}
