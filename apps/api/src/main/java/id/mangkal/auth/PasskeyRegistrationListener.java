package id.mangkal.auth;

import id.mangkal.common.AuditLog;
import id.mangkal.common.AuditLog.AuditEntry;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class PasskeyRegistrationListener {

    private final PasskeyRepository passkeys;
    private final AppUserRepository users;
    private final AuditLog audit;

    PasskeyRegistrationListener(PasskeyRepository passkeys, AppUserRepository users, AuditLog audit) {
        this.passkeys = passkeys;
        this.users = users;
        this.audit = audit;
    }

    @Transactional
    void registered(String userEntityId) {
        passkeys.ownerOfEntity(userEntityId).flatMap(users::findById).ifPresent(user -> {
            if (user.role() == Role.ADMIN || user.role() == Role.SUPERADMIN) {
                users.setPasskeyRequired(user.id(), true);
            }
            audit.record(AuditEntry.of(user.id(), "PASSKEY_REGISTERED", "app_users", user.id()));
        });
    }
}
