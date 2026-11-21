package id.mangkal.channel.simulator;

import id.mangkal.conversation.ChatMessage;
import java.time.OffsetDateTime;
import java.util.List;

public record SimTurn(OffsetDateTime simClock, List<ChatMessage> messages, boolean dayFinished) {}
