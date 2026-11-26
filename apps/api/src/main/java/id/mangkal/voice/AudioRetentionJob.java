package id.mangkal.voice;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
class AudioRetentionJob {

    private final AudioService audio;

    AudioRetentionJob(AudioService audio) {
        this.audio = audio;
    }

    @Scheduled(cron = "0 0 3 * * *", zone = "Asia/Jakarta")
    void purgeExpired() {
        audio.purgeExpired();
    }
}
