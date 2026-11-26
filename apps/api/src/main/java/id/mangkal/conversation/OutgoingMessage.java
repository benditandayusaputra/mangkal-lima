package id.mangkal.conversation;

import id.mangkal.geo.GeoPoint;
import id.mangkal.jobs.MessageTemplate;
import java.util.List;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

public sealed interface OutgoingMessage {

    ChatMessage toChat();

    record Text(String text) implements OutgoingMessage {

        @Override
        public ChatMessage toChat() {
            return new ChatMessage(ChatMessageKind.TEXT, text, List.of(), null, null, null, null);
        }
    }

    record Buttons(String text, List<ChatButton> buttons) implements OutgoingMessage {

        public Buttons {
            buttons = List.copyOf(buttons);
        }

        @Override
        public ChatMessage toChat() {
            return new ChatMessage(ChatMessageKind.BUTTONS, text, buttons, null, null, null, null);
        }
    }

    record Audio(UUID planId, String url, int durationMs) implements OutgoingMessage {

        @Override
        public ChatMessage toChat() {
            return new ChatMessage(ChatMessageKind.AUDIO, null, List.of(), url, durationMs, null, null);
        }
    }

    record Location(GeoPoint point, String label) implements OutgoingMessage {

        @Override
        public ChatMessage toChat() {
            return new ChatMessage(ChatMessageKind.LOCATION, null, List.of(), null, null, point, label);
        }
    }

    record LocationRequest(String text) implements OutgoingMessage {

        @Override
        public ChatMessage toChat() {
            return new ChatMessage(ChatMessageKind.LOCATION_REQUEST, text, List.of(), null, null, null, null);
        }
    }

    record Template(
            MessageTemplate template,
            List<String> parameters,
            String renderedText,
            @Nullable Location header,
            List<ChatButton> quickReplies,
            @Nullable String urlParameter)
            implements OutgoingMessage {

        public Template {
            parameters = List.copyOf(parameters);
            quickReplies = List.copyOf(quickReplies);
        }

        @Override
        public ChatMessage toChat() {
            Location location = header;
            return new ChatMessage(
                    ChatMessageKind.TEMPLATE,
                    renderedText,
                    quickReplies,
                    null,
                    null,
                    location == null ? null : location.point(),
                    location == null ? null : location.label());
        }
    }
}
