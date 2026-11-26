package id.mangkal.auth;

import id.mangkal.common.ApiException;
import id.mangkal.common.AuditLog;
import id.mangkal.common.AuditLog.AuditEntry;
import id.mangkal.common.Ids;
import id.mangkal.common.PageView;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminUserService {

    private final AppUserRepository users;
    private final PasskeyRepository passkeys;
    private final PasswordEncoder encoder;
    private final PasswordPolicy policy;
    private final AuditLog audit;

    AdminUserService(
            AppUserRepository users,
            PasskeyRepository passkeys,
            PasswordEncoder encoder,
            PasswordPolicy policy,
            AuditLog audit) {
        this.users = users;
        this.passkeys = passkeys;
        this.encoder = encoder;
        this.policy = policy;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public PageView<AdminUserView> list(int page, int size) {
        return new PageView<>(
                users.findAdmins(size, page * size).stream().map(this::toView).toList(), users.countAdmins());
    }

    @Transactional
    public AdminUserView create(UUID actorId, AdminUserRequest request) {
        if (request.role() != Role.ADMIN && request.role() != Role.SUPERADMIN) {
            throw ApiException.invalid("role", "Peran harus ADMIN atau SUPERADMIN");
        }
        String email = request.email().strip().toLowerCase(Locale.ROOT);
        policy.check(request.password());
        if (users.emailExists(email)) {
            throw ApiException.conflict();
        }
        UUID id = Ids.newId();
        users.insert(new NewUser(
                id, email, request.role(), request.displayName().strip(), encoder.encode(request.password())));
        audit.record(AuditEntry.of(actorId, "ADMIN_CREATED", "app_users", id)
                .with(Map.of("role", request.role().name())));
        return toView(findAdmin(id));
    }

    @Transactional
    public AdminUserView update(UUID actorId, UUID id, AdminUserUpdateRequest request) {
        UserRecord user = findAdmin(id);
        String displayName = request.displayName() == null
                ? user.displayName()
                : request.displayName().strip();
        boolean isDisabled = request.disabled() == null ? user.isDisabled() : request.disabled();
        users.updateProfile(id, displayName, isDisabled);
        audit.record(AuditEntry.of(actorId, "ADMIN_UPDATED", "app_users", id));
        return toView(findAdmin(id));
    }

    @Transactional
    public void delete(UUID actorId, UUID id) {
        if (actorId.equals(id)) {
            throw ApiException.conflict();
        }
        findAdmin(id);
        users.delete(id);
        audit.record(AuditEntry.of(actorId, "ADMIN_DELETED", "app_users", id));
    }

    @Transactional(readOnly = true)
    public void requireAdmin(UUID id) {
        findAdmin(id);
    }

    private UserRecord findAdmin(UUID id) {
        return users.findById(id)
                .filter(user -> user.role() == Role.ADMIN || user.role() == Role.SUPERADMIN)
                .orElseThrow(ApiException::notFound);
    }

    private AdminUserView toView(UserRecord user) {
        return new AdminUserView(
                user.id(),
                String.valueOf(user.email()),
                user.displayName(),
                user.role(),
                passkeys.countByUser(user.id()) > 0,
                user.isDisabled());
    }
}
