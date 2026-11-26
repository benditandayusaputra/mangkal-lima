package id.mangkal.jobs;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public record OutboxJob(UUID id, OutboxKind kind, Map<String, String> payload, OffsetDateTime runAt, int attempts) {

    public static final String SIM_SESSION = "simSessionId";

    public OutboxJob {
        payload = Map.copyOf(payload);
    }

    public String required(String key) {
        return optional(key).orElseThrow(() -> new IllegalStateException("Outbox payload lacks " + key));
    }

    public Optional<String> optional(String key) {
        return Optional.ofNullable(payload.get(key));
    }

    public UUID uuid(String key) {
        return UUID.fromString(required(key));
    }
}
