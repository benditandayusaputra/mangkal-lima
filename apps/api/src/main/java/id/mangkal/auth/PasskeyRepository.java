package id.mangkal.auth;

import java.sql.Timestamp;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class PasskeyRepository {

    private static final String OWNED_BY = """
            from user_credentials c join user_entities e on e.id = c.user_entity_user_id
            where e.name = :userId
            """;

    private final JdbcClient jdbc;

    PasskeyRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    List<PasskeyView> findByUser(UUID userId) {
        return jdbc.sql("select c.credential_id, c.label, c.created, c.last_used " + OWNED_BY + " order by c.created")
                .param("userId", userId.toString())
                .query((rs, row) -> new PasskeyView(
                        rs.getString("credential_id"),
                        rs.getString("label"),
                        toOffset(rs.getTimestamp("created")),
                        rs.getTimestamp("last_used") == null ? null : toOffset(rs.getTimestamp("last_used"))))
                .list();
    }

    int countByUser(UUID userId) {
        return jdbc.sql("select count(*) " + OWNED_BY)
                .param("userId", userId.toString())
                .query(Integer.class)
                .single();
    }

    boolean isOwnedBy(String credentialId, UUID userId) {
        return jdbc.sql("select exists (select 1 " + OWNED_BY + " and c.credential_id = :credentialId)")
                .param("userId", userId.toString())
                .param("credentialId", credentialId)
                .query(Boolean.class)
                .single();
    }

    void rename(String credentialId, String label) {
        jdbc.sql("update user_credentials set label = :label where credential_id = :credentialId")
                .param("label", label)
                .param("credentialId", credentialId)
                .update();
    }

    void delete(String credentialId) {
        jdbc.sql("delete from user_credentials where credential_id = :credentialId")
                .param("credentialId", credentialId)
                .update();
    }

    void deleteAllOf(UUID userId) {
        jdbc.sql("""
                delete from user_credentials where user_entity_user_id in
                    (select id from user_entities where name = :userId)
                """).param("userId", userId.toString()).update();
    }

    Optional<UUID> ownerOfEntity(String userEntityId) {
        return jdbc.sql("select name from user_entities where id = :id")
                .param("id", userEntityId)
                .query(String.class)
                .optional()
                .map(UUID::fromString);
    }

    private static OffsetDateTime toOffset(Timestamp timestamp) {
        return timestamp.toInstant().atOffset(ZoneOffset.UTC);
    }
}
