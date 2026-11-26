package id.mangkal.voice;

import id.mangkal.jobs.OutboxHandler;
import id.mangkal.jobs.OutboxJob;
import id.mangkal.jobs.OutboxKeys;
import id.mangkal.jobs.OutboxKind;
import id.mangkal.jobs.OutboxOutcome;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
class AudioHandler implements OutboxHandler {

    private final AudioService audio;

    AudioHandler(AudioService audio) {
        this.audio = audio;
    }

    @Override
    public Set<OutboxKind> kinds() {
        return Set.of(OutboxKind.GENERATE_AUDIO);
    }

    @Override
    public OutboxOutcome handle(OutboxJob job) {
        return audio.generate(job.uuid(OutboxKeys.PLAN)) ? OutboxOutcome.DONE : OutboxOutcome.SKIPPED;
    }
}
