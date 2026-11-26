package id.mangkal.voice;

import java.util.UUID;
import org.jspecify.annotations.Nullable;

public final class AudioMedia {

    private final UUID assetId;
    private final byte[] bytes;
    private final @Nullable String providerMediaId;

    AudioMedia(UUID assetId, byte[] bytes, @Nullable String providerMediaId) {
        this.assetId = assetId;
        this.bytes = bytes.clone();
        this.providerMediaId = providerMediaId;
    }

    public UUID assetId() {
        return assetId;
    }

    public byte[] bytes() {
        return bytes.clone();
    }

    public @Nullable String providerMediaId() {
        return providerMediaId;
    }
}
