package id.mangkal.auth;

import java.util.UUID;
import org.jspecify.annotations.Nullable;

public record SessionUser(
        UUID id,
        Role role,
        String displayName,
        boolean hasPasskey,
        boolean passkeyRequired,
        @Nullable UUID vendorId) {}
