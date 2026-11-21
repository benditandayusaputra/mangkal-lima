package id.mangkal.auth;

import java.util.UUID;

public record AdminUserView(
        UUID id, String email, String displayName, Role role, boolean hasPasskey, boolean disabled) {}
