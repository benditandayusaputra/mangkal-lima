package id.mangkal.vendor;

import java.time.OffsetDateTime;

public record LoginLinkView(String url, String qrSvg, OffsetDateTime expiresAt, boolean sentToWhatsapp) {}
