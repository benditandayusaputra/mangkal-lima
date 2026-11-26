package id.mangkal.common;

import java.util.Map;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class AuditLog {

    private final JdbcClient jdbc;
    private final JsonMapper json;

    AuditLog(JdbcClient jdbc, JsonMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    public void record(AuditEntry entry) {
        jdbc.sql("""
                insert into audit_logs (actor_id, action, entity, entity_id, meta)
                values (:actor, :action, :entity, :entityId, cast(:meta as jsonb))
                """)
                .param("actor", entry.actorId())
                .param("action", entry.action())
                .param("entity", entry.entity())
                .param("entityId", entry.entityId())
                .param("meta", json.writeValueAsString(entry.meta()))
                .update();
    }

    public record AuditEntry(
            @Nullable UUID actorId,
            String action,
            String entity,
            @Nullable String entityId,
            Map<String, Object> meta) {

        public static AuditEntry of(@Nullable UUID actorId, String action, String entity, @Nullable Object entityId) {
            return new AuditEntry(actorId, action, entity, entityId == null ? null : entityId.toString(), Map.of());
        }

        public AuditEntry with(Map<String, Object> details) {
            return new AuditEntry(actorId, action, entity, entityId, Map.copyOf(details));
        }
    }
}
