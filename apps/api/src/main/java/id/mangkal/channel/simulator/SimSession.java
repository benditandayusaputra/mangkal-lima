package id.mangkal.channel.simulator;

import id.mangkal.common.SecureTokens;
import java.time.OffsetDateTime;
import java.util.HexFormat;
import java.util.UUID;

record SimSession(
        UUID id,
        String tokenHashHex,
        UUID vendorId,
        OffsetDateTime simClock,
        OffsetDateTime expiresAt,
        SimPersona persona) {

    static String hashOf(String token) {
        return HexFormat.of().formatHex(SecureTokens.hash(token));
    }

    boolean isOpenedBy(String token, OffsetDateTime now) {
        return now.isBefore(expiresAt)
                && SecureTokens.matches(token, HexFormat.of().parseHex(tokenHashHex));
    }
}
