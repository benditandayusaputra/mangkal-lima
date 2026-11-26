package id.mangkal.auth;

import id.mangkal.common.ApiException;
import id.mangkal.common.ErrorCode;
import id.mangkal.common.Jakarta;
import id.mangkal.common.MangkalProperties;
import id.mangkal.common.SecureTokens;
import java.time.Clock;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoginLinkService {

    private static final Duration LIFETIME = Duration.ofMinutes(15);

    private final JdbcClient jdbc;
    private final Clock clock;
    private final MangkalProperties properties;

    LoginLinkService(JdbcClient jdbc, Clock clock, MangkalProperties properties) {
        this.jdbc = jdbc;
        this.clock = clock;
        this.properties = properties;
    }

    @Transactional
    public IssuedLink issue(UUID userId) {
        String token = SecureTokens.newToken();
        OffsetDateTime expiresAt = Jakarta.now(clock).plus(LIFETIME);
        jdbc.sql("insert into login_links (token_hash, user_id, expires_at) values (:hash, :userId, :expiresAt)")
                .param("hash", SecureTokens.hash(token))
                .param("userId", userId)
                .param("expiresAt", expiresAt)
                .update();
        return new IssuedLink(token, properties.appBaseUrl() + "/m/" + token, expiresAt);
    }

    @Transactional
    UUID consume(String token) {
        int used = jdbc.sql("""
                        update login_links set used_at = :now
                        where token_hash = :hash and used_at is null and expires_at > :now
                        """)
                .param("hash", SecureTokens.hash(token))
                .param("now", Jakarta.now(clock))
                .update();
        if (used == 0) {
            throw new ApiException(ErrorCode.LINK_EXPIRED);
        }
        return jdbc.sql("select user_id from login_links where token_hash = :hash")
                .param("hash", SecureTokens.hash(token))
                .query(UUID.class)
                .single();
    }
}
