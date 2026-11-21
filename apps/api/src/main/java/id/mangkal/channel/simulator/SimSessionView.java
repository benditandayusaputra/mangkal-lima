package id.mangkal.channel.simulator;

import id.mangkal.conversation.ChatMessage;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record SimSessionView(
        UUID id,
        String token,
        SimPersona persona,
        OffsetDateTime simClock,
        OffsetDateTime expiresAt,
        List<ChatMessage> messages) {}
