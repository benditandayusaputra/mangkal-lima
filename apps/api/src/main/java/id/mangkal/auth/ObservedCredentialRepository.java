package id.mangkal.auth;

import java.util.List;
import org.jspecify.annotations.Nullable;
import org.springframework.security.web.webauthn.api.Bytes;
import org.springframework.security.web.webauthn.api.CredentialRecord;
import org.springframework.security.web.webauthn.management.UserCredentialRepository;

final class ObservedCredentialRepository implements UserCredentialRepository {

    private final UserCredentialRepository delegate;
    private final PasskeyRegistrationListener listener;

    ObservedCredentialRepository(UserCredentialRepository delegate, PasskeyRegistrationListener listener) {
        this.delegate = delegate;
        this.listener = listener;
    }

    @Override
    public void delete(Bytes credentialId) {
        delegate.delete(credentialId);
    }

    @Override
    public void save(CredentialRecord credentialRecord) {
        boolean isNew = delegate.findByCredentialId(credentialRecord.getCredentialId()) == null;
        delegate.save(credentialRecord);
        if (isNew) {
            listener.registered(credentialRecord.getUserEntityUserId().toBase64UrlString());
        }
    }

    @Override
    public @Nullable CredentialRecord findByCredentialId(Bytes credentialId) {
        return delegate.findByCredentialId(credentialId);
    }

    @Override
    public List<CredentialRecord> findByUserId(Bytes userId) {
        return delegate.findByUserId(userId);
    }
}
