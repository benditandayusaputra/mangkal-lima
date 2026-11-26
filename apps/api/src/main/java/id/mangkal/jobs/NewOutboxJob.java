package id.mangkal.jobs;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;
import org.jspecify.annotations.Nullable;

public record NewOutboxJob(
        OutboxKind kind,
        Map<String, String> payload,
        OffsetDateTime runAt,
        @Nullable String dedupeKey) {

    public NewOutboxJob {
        payload = Map.copyOf(payload);
    }

    public NewOutboxJob withPayload(String key, String value) {
        Map<String, String> extended = new HashMap<>(payload);
        extended.put(key, value);
        return new NewOutboxJob(kind, extended, runAt, dedupeKey == null ? null : dedupeKey + ":" + value);
    }
}
