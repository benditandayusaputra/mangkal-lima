package id.mangkal.auth;

import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

public record AdminUserUpdateRequest(
        @Nullable @Size(min = 1, max = 80) String displayName,
        @Nullable Boolean disabled) {}
