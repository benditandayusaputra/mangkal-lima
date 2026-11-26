package id.mangkal.auth;

import java.util.UUID;
import org.jspecify.annotations.Nullable;

public record NewUser(
        UUID id,
        @Nullable String email,
        Role role,
        String displayName,
        @Nullable String passwordHash) {}
