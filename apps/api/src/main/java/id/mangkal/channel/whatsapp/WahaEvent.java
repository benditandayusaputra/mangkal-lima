package id.mangkal.channel.whatsapp;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.jspecify.annotations.Nullable;

@JsonIgnoreProperties(ignoreUnknown = true)
record WahaEvent(String event, @Nullable Message payload) {

    private static final String MESSAGE_EVENT = "message";
    private static final String PERSONAL_CHAT = "@c.us";
    private static final String LINKED_ID = "@lid";

    boolean isPersonalMessage() {
        Message message = payload;
        return MESSAGE_EVENT.equals(event)
                && message != null
                && !message.fromMe()
                && (message.from().endsWith(PERSONAL_CHAT) || message.isFromLinkedId());
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Message(
            String id,
            long timestamp,
            String from,
            boolean fromMe,
            @Nullable String body,
            boolean hasMedia,
            @Nullable Media media,
            @Nullable Location location) {

        boolean isFromLinkedId() {
            return from.endsWith(LINKED_ID);
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Media(@Nullable String mimetype) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Location(double latitude, double longitude) {}
}
