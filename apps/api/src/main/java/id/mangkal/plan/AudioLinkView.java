package id.mangkal.plan;

import java.time.OffsetDateTime;

public record AudioLinkView(String url, int durationMs, OffsetDateTime expiresAt) {}
