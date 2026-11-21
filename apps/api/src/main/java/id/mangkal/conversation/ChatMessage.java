package id.mangkal.conversation;

import id.mangkal.geo.GeoPoint;
import java.util.List;
import org.jspecify.annotations.Nullable;

public record ChatMessage(
        ChatMessageKind kind,
        @Nullable String text,
        List<ChatButton> buttons,
        @Nullable String url,
        @Nullable Integer durationMs,
        @Nullable GeoPoint location,
        @Nullable String label) {}
