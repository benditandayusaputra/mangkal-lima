package id.mangkal.auth;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class AppUserRepository {

    private static final String SELECT_USER = """
            select u.id, u.email, u.role, u.display_name, u.password_hash, u.disabled_at is not null as disabled,
                   u.passkey_required, v.id as vendor_id
            from app_users u
            left join vendors v on v.user_id = u.id and v.status <> 'DELETED'
            """;

    private final JdbcClient jdbc;

    AppUserRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    Optional<UserRecord> findById(UUID id) {
        return jdbc.sql(SELECT_USER + " where u.id = :id")
                .param("id", id)
                .query(this::toUser)
                .optional();
    }

    Optional<UserRecord> findByEmail(String email) {
        return jdbc.sql(SELECT_USER + " where u.email = :email")
                .param("email", email)
                .query(this::toUser)
                .optional();
    }

    boolean emailExists(String email) {
        return jdbc.sql("select exists (select 1 from app_users where email = :email)")
                .param("email", email)
                .query(Boolean.class)
                .single();
    }

    void insert(NewUser user) {
        jdbc.sql("""
                insert into app_users (id, email, role, display_name, password_hash)
                values (:id, :email, :role, :displayName, :passwordHash)
                """)
                .param("id", user.id())
                .param("email", user.email())
                .param("role", user.role().name())
                .param("displayName", user.displayName())
                .param("passwordHash", user.passwordHash())
                .update();
    }

    List<UserRecord> findAdmins(int limit, int offset) {
        return jdbc.sql(SELECT_USER
                        + " where u.role in ('ADMIN','SUPERADMIN') order by u.created_at limit :limit offset :offset")
                .param("limit", limit)
                .param("offset", offset)
                .query(this::toUser)
                .list();
    }

    long countAdmins() {
        return jdbc.sql("select count(*) from app_users where role in ('ADMIN','SUPERADMIN')")
                .query(Long.class)
                .single();
    }

    void updateProfile(UUID id, String displayName, boolean isDisabled) {
        jdbc.sql("""
                update app_users set display_name = :displayName,
                    disabled_at = case when :disabled then coalesce(disabled_at, now()) else null end
                where id = :id
                """)
                .param("id", id)
                .param("displayName", displayName)
                .param("disabled", isDisabled)
                .update();
    }

    void updateDisplayName(UUID id, String displayName) {
        jdbc.sql("update app_users set display_name = :displayName where id = :id")
                .param("id", id)
                .param("displayName", displayName)
                .update();
    }

    void setPasskeyRequired(UUID id, boolean isRequired) {
        jdbc.sql("update app_users set passkey_required = :required where id = :id")
                .param("id", id)
                .param("required", isRequired)
                .update();
    }

    void delete(UUID id) {
        jdbc.sql("delete from app_users where id = :id").param("id", id).update();
    }

    private UserRecord toUser(ResultSet rs, int row) throws SQLException {
        return new UserRecord(
                rs.getObject("id", UUID.class),
                rs.getString("email"),
                Role.valueOf(rs.getString("role")),
                rs.getString("display_name"),
                rs.getString("password_hash"),
                rs.getBoolean("disabled"),
                rs.getBoolean("passkey_required"),
                rs.getObject("vendor_id", UUID.class));
    }
}
