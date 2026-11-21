package id.mangkal.channel.simulator;

import id.mangkal.conversation.ChatMessage;
import id.mangkal.conversation.MessageDirection;
import java.time.OffsetDateTime;

public record TranscriptEntry(MessageDirection direction, OffsetDateTime at, ChatMessage message) {}
