package id.mangkal.auth;

import id.mangkal.common.ApiException;
import id.mangkal.common.AuditLog;
import id.mangkal.common.AuditLog.AuditEntry;
import id.mangkal.common.ErrorCode;
import id.mangkal.common.Ids;
import id.mangkal.common.RateLimitPolicy;
import id.mangkal.common.RateLimiter;
import java.util.Locale;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final String TIMING_DUMMY_PASSWORD = "mangkal-timing-equalizer";

    private final AppUserRepository users;
    private final PasskeyRepository passkeys;
    private final PasswordEncoder encoder;
    private final PasswordPolicy policy;
    private final RateLimiter limiter;
    private final AuditLog audit;
    private final String dummyHash;

    AuthService(
            AppUserRepository users,
            PasskeyRepository passkeys,
            PasswordPolicy policy,
            PasswordEncoder encoder,
            RateLimiter limiter,
            AuditLog audit) {
        this.users = users;
        this.passkeys = passkeys;
        this.policy = policy;
        this.encoder = encoder;
        this.limiter = limiter;
        this.audit = audit;
        this.dummyHash = encoder.encode(TIMING_DUMMY_PASSWORD);
    }

    @Transactional
    public MangkalUser registerCompanion(RegisterRequest request) {
        String email = normalize(request.email());
        policy.check(request.password());
        if (users.emailExists(email)) {
            throw ApiException.conflict();
        }
        UUID id = Ids.newId();
        users.insert(new NewUser(
                id, email, Role.COMPANION, request.displayName().strip(), encoder.encode(request.password())));
        return new MangkalUser(users.findById(id).orElseThrow());
    }

    @Transactional
    public MangkalUser login(LoginRequest request) {
        String email = normalize(request.email());
        limiter.consume(RateLimitPolicy.LOGIN_PER_ACCOUNT, email);
        UserRecord user = users.findByEmail(email).orElse(null);
        String hash = user == null || user.passwordHash() == null ? dummyHash : user.passwordHash();
        boolean isMatch = encoder.matches(request.password(), hash);
        if (user == null || user.passwordHash() == null || !isMatch || user.isDisabled()) {
            throw new ApiException(ErrorCode.UNAUTHENTICATED);
        }
        MangkalUser principal = new MangkalUser(user);
        if (principal.isAdmin() && user.isPasskeyRequired()) {
            audit.record(AuditEntry.of(user.id(), "PASSWORD_LOGIN_REJECTED", "app_users", user.id()));
            throw new ApiException(ErrorCode.PASSKEY_REQUIRED);
        }
        return principal;
    }

    @Transactional(readOnly = true)
    public MangkalUser userById(UUID id) {
        UserRecord user = users.findById(id)
                .filter(found -> !found.isDisabled())
                .orElseThrow(() -> new ApiException(ErrorCode.LINK_EXPIRED));
        return new MangkalUser(user);
    }

    @Transactional(readOnly = true)
    public SessionUser sessionOf(UUID userId) {
        UserRecord user = users.findById(userId).orElseThrow(() -> new ApiException(ErrorCode.UNAUTHENTICATED));
        return new SessionUser(
                user.id(),
                user.role(),
                user.displayName(),
                passkeys.countByUser(user.id()) > 0,
                user.isPasskeyRequired(),
                user.vendorId());
    }

    private static String normalize(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
