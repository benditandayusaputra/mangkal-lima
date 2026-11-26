package id.mangkal.voice;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("mangkal.tts")
record TtsProperties(@DefaultValue("") String credentialsFile) {

    boolean isConfigured() {
        return !credentialsFile.isBlank();
    }
}
