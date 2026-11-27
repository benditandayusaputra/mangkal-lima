package id.mangkal.auth;

import id.mangkal.common.Ids;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {

    private final AppUserRepository users;
    private final SessionTerminator sessions;

    AccountService(AppUserRepository users, SessionTerminator sessions) {
        this.users = users;
        this.sessions = sessions;
    }

    @Transactional
    public UUID createVendorAccount(String nickname) {
        UUID id = Ids.newId();
        users.insert(new NewUser(id, null, Role.VENDOR, nickname, null));
        return id;
    }

    @Transactional
    public UUID ensureStaffAccount(String email, Role role, String displayName) {
        UUID id = users.findByEmail(email).map(UserRecord::id).orElseGet(() -> {
            UUID created = Ids.newId();
            users.insert(new NewUser(created, email, role, displayName, null));
            return created;
        });
        users.setPasskeyRequired(id, false);
        return id;
    }

    @Transactional
    public void renameVendorAccount(UUID userId, String nickname) {
        users.updateDisplayName(userId, nickname);
    }

    @Transactional
    public void deleteVendorAccount(UUID userId) {
        sessions.endAll(userId);
        users.delete(userId);
    }
}
