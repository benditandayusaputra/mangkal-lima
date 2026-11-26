package id.mangkal.channel.simulator;

import id.mangkal.common.Jakarta;
import id.mangkal.conversation.ChatMessage;
import id.mangkal.conversation.ChatMessageKind;
import id.mangkal.conversation.MessageDirection;
import java.time.OffsetDateTime;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.json.JsonMapper;

@Repository
class SimRepository {

    private final JdbcClient jdbc;
    private final JsonMapper json;

    SimRepository(JdbcClient jdbc, JsonMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    void insert(SimSession session) {
        jdbc.sql("""
                insert into sim_sessions (id, token_hash, vendor_id, sim_clock, expires_at, persona)
                values (:id, :hash, :vendor, :clock, :expires, :persona)
                """)
                .param("id", session.id())
                .param("hash", HexFormat.of().parseHex(session.tokenHashHex()))
                .param("vendor", session.vendorId())
                .param("clock", session.simClock())
                .param("expires", session.expiresAt())
                .param("persona", session.persona().name())
                .update();
    }

    Optional<SimSession> find(UUID id) {
        return jdbc.sql(
                        "select id, token_hash, vendor_id, sim_clock, expires_at, persona from sim_sessions where id = :id")
                .param("id", id)
                .query((rs, row) -> new SimSession(
                        rs.getObject("id", UUID.class),
                        HexFormat.of().formatHex(rs.getBytes("token_hash")),
                        rs.getObject("vendor_id", UUID.class),
                        Jakarta.local(rs.getObject("sim_clock", OffsetDateTime.class)),
                        Jakarta.local(rs.getObject("expires_at", OffsetDateTime.class)),
                        SimPersona.valueOf(rs.getString("persona"))))
                .optional();
    }

    void moveClock(UUID id, OffsetDateTime simClock) {
        jdbc.sql("update sim_sessions set sim_clock = :clock where id = :id")
                .param("id", id)
                .param("clock", simClock)
                .update();
    }

    List<StoredEntry> transcript(String sessionId) {
        return jdbc.sql("""
                        select m.id, m.direction, m.created_at, m.body::text as body
                        from messages m join conversations c on c.id = m.conversation_id
                        where c.channel = 'SIMULATOR' and c.external_id = :session
                        order by m.id
                        """)
                .param("session", sessionId)
                .query((rs, row) -> new StoredEntry(
                        rs.getObject("id", UUID.class),
                        MessageDirection.valueOf(rs.getString("direction")),
                        rs.getObject("created_at", OffsetDateTime.class),
                        toChat(MessageDirection.valueOf(rs.getString("direction")), rs.getString("body"))))
                .list();
    }

    List<UUID> expiredDemoVendors(OffsetDateTime now) {
        return jdbc.sql("""
                        select s.vendor_id from sim_sessions s join vendors v on v.id = s.vendor_id
                        where s.expires_at <= :now and v.is_demo
                        """).param("now", now).query(UUID.class).list();
    }

    private ChatMessage toChat(MessageDirection direction, String body) {
        if (direction == MessageDirection.OUT) {
            return json.readValue(body, OutboundBody.class).message();
        }
        InboundBody inbound = json.readValue(body, InboundBody.class);
        return new ChatMessage(ChatMessageKind.TEXT, inbound.payload(), List.of(), null, null, null, null);
    }

    record StoredEntry(UUID id, MessageDirection direction, OffsetDateTime at, ChatMessage message) {}

    record OutboundBody(ChatMessage message, String purpose) {}

    record InboundBody(String type, String payload) {}
}
