package id.mangkal.voice;

import java.time.OffsetDateTime;
import java.util.UUID;

record AudioAsset(
        UUID id, UUID planId, String path, int durationMs, OffsetDateTime createdAt, OffsetDateTime expiresAt) {}
