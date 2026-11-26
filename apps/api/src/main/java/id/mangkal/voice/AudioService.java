package id.mangkal.voice;

import id.mangkal.common.ApiException;
import id.mangkal.common.Ids;
import id.mangkal.common.Jakarta;
import id.mangkal.plan.AudioLinkView;
import id.mangkal.plan.PlanQueryService;
import id.mangkal.plan.PlanView;
import java.time.Clock;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AudioService {

    private static final Duration RETENTION = Duration.ofDays(7);
    private static final Duration LINK_LIFETIME = Duration.ofHours(1);
    private static final int SPOKEN_CHARACTERS_PER_SECOND = 14;
    private static final int MILLIS_PER_SECOND = 1000;

    private final AudioRepository audio;
    private final AudioStore store;
    private final MediaSigner signer;
    private final SpeechSynthesizer synthesizer;
    private final PlanQueryService plans;
    private final Clock clock;

    AudioService(
            AudioRepository audio,
            AudioStore store,
            MediaSigner signer,
            SpeechSynthesizer synthesizer,
            PlanQueryService plans,
            Clock clock) {
        this.audio = audio;
        this.store = store;
        this.signer = signer;
        this.synthesizer = synthesizer;
        this.plans = plans;
        this.clock = clock;
    }

    public boolean generate(UUID planId) {
        Optional<PlanView> plan =
                plans.byId(planId).filter(found -> !found.stops().isEmpty());
        if (plan.isEmpty()) {
            return false;
        }
        String script = AudioScript.of(nicknameOf(planId), plan.get());
        return synthesizer
                .synthesize(script)
                .map(bytes -> save(planId, bytes, script))
                .orElse(false);
    }

    @Transactional(readOnly = true)
    public Optional<AudioLinkView> linkFor(UUID planId) {
        OffsetDateTime now = Jakarta.now(clock);
        return audio.latestFor(planId, now).map(asset -> {
            OffsetDateTime expiresAt = now.plus(LINK_LIFETIME);
            return new AudioLinkView(signer.url(asset.id(), expiresAt.toInstant()), asset.durationMs(), expiresAt);
        });
    }

    @Transactional(readOnly = true)
    public Optional<AudioMedia> media(UUID planId) {
        return audio.latestFor(planId, Jakarta.now(clock))
                .map(asset -> new AudioMedia(
                        asset.id(),
                        store.read(asset.path()),
                        audio.providerMediaId(asset.id()).orElse(null)));
    }

    @Transactional
    public void rememberProviderMedia(UUID assetId, String providerMediaId) {
        audio.setProviderMediaId(assetId, providerMediaId);
    }

    @Transactional(readOnly = true)
    public String textScript(UUID planId) {
        PlanView plan = plans.byId(planId).orElseThrow(ApiException::notFound);
        return AudioScript.asText(nicknameOf(planId), plan);
    }

    @Transactional(readOnly = true)
    byte[] read(UUID audioId, long expiry, String signature) {
        if (!signer.isValid(audioId, expiry, signature, clock.instant())) {
            throw ApiException.notFound();
        }
        AudioAsset asset = audio.byId(audioId).orElseThrow(ApiException::notFound);
        return store.read(asset.path());
    }

    private boolean save(UUID planId, byte[] bytes, String script) {
        UUID id = Ids.newId();
        OffsetDateTime now = Jakarta.now(clock);
        int durationMs = script.length() * MILLIS_PER_SECOND / SPOKEN_CHARACTERS_PER_SECOND;
        audio.insert(new AudioAsset(id, planId, store.write(id, bytes), durationMs, now, now.plus(RETENTION)));
        return true;
    }

    @Transactional
    public int purgeExpired() {
        List<AudioAsset> expired = audio.expired(Jakarta.now(clock));
        expired.forEach(asset -> {
            store.delete(asset.path());
            audio.delete(asset.id());
        });
        return expired.size();
    }

    private String nicknameOf(UUID planId) {
        return audio.nicknameOfPlanVendor(planId).orElse("Bapak");
    }
}
