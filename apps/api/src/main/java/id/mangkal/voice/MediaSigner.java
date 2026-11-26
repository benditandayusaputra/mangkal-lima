package id.mangkal.voice;

import id.mangkal.common.HmacSigner;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
class MediaSigner {

    private final HmacSigner signer;

    MediaSigner(MediaProperties properties) {
        this.signer = new HmacSigner(properties.signingKey());
    }

    String url(UUID audioId, Instant expiresAt) {
        long expiry = expiresAt.getEpochSecond();
        return "/media/audio/" + audioId + ".ogg?exp=" + expiry + "&sig=" + signer.signHex(payload(audioId, expiry));
    }

    boolean isValid(UUID audioId, long expiry, String signature, Instant now) {
        return now.getEpochSecond() < expiry
                && signer.verifyHex(payload(audioId, expiry).getBytes(StandardCharsets.UTF_8), signature);
    }

    private static String payload(UUID audioId, long expiry) {
        return audioId + ":" + expiry;
    }
}
