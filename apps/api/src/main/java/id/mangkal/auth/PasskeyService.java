package id.mangkal.auth;

import id.mangkal.common.ApiException;
import id.mangkal.common.AuditLog;
import id.mangkal.common.AuditLog.AuditEntry;
import id.mangkal.common.ErrorCode;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PasskeyService {

    private final PasskeyRepository passkeys;
    private final AppUserRepository users;
    private final SessionTerminator sessions;
    private final AuditLog audit;

    PasskeyService(PasskeyRepository passkeys, AppUserRepository users, SessionTerminator sessions, AuditLog audit) {
        this.passkeys = passkeys;
        this.users = users;
        this.sessions = sessions;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public List<PasskeyView> list(UUID userId) {
        return passkeys.findByUser(userId);
    }

    @Transactional
    public PasskeyView rename(UUID userId, String credentialId, String label) {
        requireOwned(userId, credentialId);
        passkeys.rename(credentialId, label.strip());
        return passkeys.findByUser(userId).stream()
                .filter(passkey -> passkey.id().equals(credentialId))
                .findFirst()
                .orElseThrow(ApiException::notFound);
    }

    @Transactional
    public void deleteOwn(MangkalUser user, String credentialId, String currentSessionId) {
        requireOwned(user.id(), credentialId);
        UserRecord record = users.findById(user.id()).orElseThrow(ApiException::notFound);
        if (record.isPasskeyRequired() && passkeys.countByUser(user.id()) == 1) {
            throw new ApiException(ErrorCode.FORBIDDEN);
        }
        passkeys.delete(credentialId);
        sessions.endAllExcept(user.id(), currentSessionId);
        audit.record(AuditEntry.of(user.id(), "PASSKEY_DELETED", "app_users", user.id()));
    }

    @Transactional
    public void revokeAll(UUID actorId, UUID targetUserId) {
        passkeys.deleteAllOf(targetUserId);
        users.setPasskeyRequired(targetUserId, false);
        sessions.endAll(targetUserId);
        audit.record(AuditEntry.of(actorId, "PASSKEYS_REVOKED", "app_users", targetUserId));
    }

    @Transactional(readOnly = true)
    public boolean hasPasskey(UUID userId) {
        return passkeys.countByUser(userId) > 0;
    }

    private void requireOwned(UUID userId, String credentialId) {
        if (!passkeys.isOwnedBy(credentialId, userId)) {
            throw ApiException.notFound();
        }
    }
}
