package id.mangkal.conversation;

import id.mangkal.common.Ids;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.json.JsonMapper;

@Repository
class ConversationRepository {

    private static final String COLUMNS =
            "select id, channel, external_id, vendor_id, state, context::text as context, last_inbound_at from conversations ";

    private final JdbcClient jdbc;
    private final JsonMapper json;

    ConversationRepository(JdbcClient jdbc, JsonMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    Optional<ConversationRef> find(ChannelKind channel, String externalId) {
        return jdbc.sql(COLUMNS + " where channel = :channel and external_id = :external")
                .param("channel", channel.name())
                .param("external", externalId)
                .query(this::toConversation)
                .optional();
    }

    ConversationRef create(ChannelKind channel, String externalId, @Nullable UUID vendorId, ConversationState state) {
        jdbc.sql("""
                insert into conversations (id, channel, external_id, vendor_id, state)
                values (:id, :channel, :external, :vendor, :state)
                on conflict (channel, external_id) do nothing
                """)
                .param("id", Ids.newId())
                .param("channel", channel.name())
                .param("external", externalId)
                .param("vendor", vendorId)
                .param("state", state.name())
                .update();
        return find(channel, externalId).orElseThrow();
    }

    void save(ConversationRef conversation) {
        jdbc.sql(
                        "update conversations set state = :state, context = cast(:context as jsonb), vendor_id = :vendor where id = :id")
                .param("id", conversation.id())
                .param("state", conversation.state().name())
                .param("context", json.writeValueAsString(conversation.context()))
                .param("vendor", conversation.vendorId())
                .update();
    }

    void touchInbound(UUID conversationId, OffsetDateTime at) {
        jdbc.sql("update conversations set last_inbound_at = :at where id = :id")
                .param("id", conversationId)
                .param("at", at)
                .update();
    }

    boolean recordInbound(UUID conversationId, @Nullable String providerMessageId, String kind, String body) {
        return jdbc.sql("""
                        insert into messages (id, conversation_id, direction, provider_message_id, kind, body, status)
                        values (:id, :conversation, 'IN', :provider, :kind, cast(:body as jsonb), 'RECEIVED')
                        on conflict (provider_message_id) do nothing
                        """)
                        .param("id", Ids.newId())
                        .param("conversation", conversationId)
                        .param("provider", providerMessageId)
                        .param("kind", kind)
                        .param("body", body)
                        .update()
                > 0;
    }

    void recordOutbound(UUID conversationId, OutboundRecord record) {
        jdbc.sql("""
                insert into messages (id, conversation_id, direction, provider_message_id, kind, body, status, error,
                                      created_at)
                values (:id, :conversation, 'OUT', :provider, :kind, cast(:body as jsonb), :status, :error, :at)
                """)
                .param("id", Ids.newId())
                .param("conversation", conversationId)
                .param("provider", record.providerMessageId())
                .param("kind", record.kind())
                .param("body", record.body())
                .param("status", record.status())
                .param("error", record.error())
                .param("at", record.at())
                .update();
    }

    int businessMessagesSince(UUID conversationId, OffsetDateTime since) {
        return jdbc.sql("""
                        select count(*) from messages
                        where conversation_id = :conversation and direction = 'OUT' and body ->> 'purpose' = 'BUSINESS'
                          and status <> 'FAILED' and created_at >= :since
                        """)
                .param("conversation", conversationId)
                .param("since", since)
                .query(Integer.class)
                .single();
    }

    List<ChatButton> lastOfferedButtons(UUID conversationId) {
        return jdbc.sql("""
                        select (body -> 'message' -> 'buttons')::text from messages
                        where conversation_id = :conversation and direction = 'OUT'
                          and jsonb_array_length(coalesce(body -> 'message' -> 'buttons', '[]'::jsonb)) > 0
                        order by created_at desc
                        limit 1
                        """)
                .param("conversation", conversationId)
                .query(String.class)
                .optional()
                .map(buttons -> List.of(json.readValue(buttons, ChatButton[].class)))
                .orElse(List.of());
    }

    void updateStatus(String providerMessageId, String status) {
        jdbc.sql("update messages set status = :status where provider_message_id = :provider and direction = 'OUT'")
                .param("provider", providerMessageId)
                .param("status", status)
                .update();
    }

    private ConversationRef toConversation(ResultSet rs, int row) throws SQLException {
        String context = rs.getString("context");
        return new ConversationRef(
                rs.getObject("id", UUID.class),
                ChannelKind.valueOf(rs.getString("channel")),
                rs.getString("external_id"),
                rs.getObject("vendor_id", UUID.class),
                ConversationState.valueOf(rs.getString("state")),
                context == null || "{}".equals(context)
                        ? ConversationContext.EMPTY
                        : json.readValue(context, ConversationContext.class),
                rs.getObject("last_inbound_at", OffsetDateTime.class));
    }

    record OutboundRecord(
            @Nullable String providerMessageId,
            String kind,
            String body,
            String status,
            @Nullable String error,
            OffsetDateTime at) {}
}
