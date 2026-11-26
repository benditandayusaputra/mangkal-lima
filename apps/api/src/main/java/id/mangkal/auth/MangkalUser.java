package id.mangkal.auth;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public final class MangkalUser implements UserDetails, CredentialsContainer {

    private static final long serialVersionUID = 1L;

    private final UUID id;
    private final Role role;
    private final String displayName;
    private final @Nullable UUID vendorId;
    private final boolean isEnabled;
    private @Nullable String passwordHash;

    MangkalUser(UserRecord user) {
        this.id = user.id();
        this.role = user.role();
        this.displayName = user.displayName();
        this.vendorId = user.vendorId();
        this.isEnabled = !user.isDisabled();
        this.passwordHash = user.passwordHash();
    }

    public UUID id() {
        return id;
    }

    public Role role() {
        return role;
    }

    public String displayName() {
        return displayName;
    }

    public @Nullable UUID vendorId() {
        return vendorId;
    }

    public boolean isAdmin() {
        return role == Role.ADMIN || role == Role.SUPERADMIN;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public @Nullable String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return id.toString();
    }

    @Override
    public boolean isEnabled() {
        return isEnabled;
    }

    @Override
    public void eraseCredentials() {
        passwordHash = null;
    }
}
