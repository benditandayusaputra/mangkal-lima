package id.mangkal.channel.whatsapp;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("mangkal.whatsapp.waha")
record WahaProperties(
        @DefaultValue("") String baseUrl,
        @DefaultValue("") String apiKey,
        @DefaultValue("default") String session,
        @DefaultValue("") String webhookSecret) {

    boolean canSend() {
        return !baseUrl.isBlank() && !apiKey.isBlank();
    }

    boolean canReceive() {
        return !webhookSecret.isBlank();
    }
}
