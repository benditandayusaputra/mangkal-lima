package id.mangkal.auth;

import java.util.UUID;
import org.jspecify.annotations.Nullable;

record UserRecord(
        UUID id,
        @Nullable String email,
        Role role,
        String displayName,
        @Nullable String passwordHash,
        boolean isDisabled,
        boolean isPasskeyRequired,
        @Nullable UUID vendorId) {}
