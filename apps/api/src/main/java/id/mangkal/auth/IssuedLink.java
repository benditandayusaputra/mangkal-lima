package id.mangkal.auth;

import java.time.OffsetDateTime;

public record IssuedLink(String token, String url, OffsetDateTime expiresAt) {}
