package id.mangkal.channel.whatsapp;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;

@JsonIgnoreProperties(ignoreUnknown = true)
record WebhookPayload(@Nullable List<Entry> entry) {

    List<Value> values() {
        List<Entry> entries = entry == null ? List.of() : entry;
        return entries.stream()
                .flatMap(item -> item.changes() == null ? Stream.empty() : item.changes().stream())
                .map(Change::value)
                .filter(Objects::nonNull)
                .toList();
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Entry(@Nullable List<Change> changes) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Change(@Nullable Value value) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Value(@Nullable List<Message> messages, @Nullable List<Status> statuses) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Message(
            String from,
            String id,
            String timestamp,
            String type,
            @Nullable Text text,
            @Nullable Interactive interactive,
            @Nullable Button button,
            @Nullable Location location) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Text(String body) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Interactive(
            @JsonProperty("button_reply") @Nullable Reply buttonReply) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Reply(String id) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Button(String payload) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Location(double latitude, double longitude) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Status(String id, String status) {}
}
