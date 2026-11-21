package id.mangkal.auth;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(enumAsRef = true)
public enum Role {
    VENDOR,
    COMPANION,
    ADMIN,
    SUPERADMIN
}
