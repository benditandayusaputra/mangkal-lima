package id.mangkal.channel.whatsapp;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("mangkal.whatsapp")
record WhatsAppProperties(
        @DefaultValue("") String phoneNumberId,
        @DefaultValue("") String accessToken,
        @DefaultValue("") String appSecret,
        @DefaultValue("") String verifyToken,
        @DefaultValue("v21.0") String graphVersion) {

    boolean canSend() {
        return !phoneNumberId.isBlank() && !accessToken.isBlank();
    }

    boolean canReceive() {
        return !appSecret.isBlank();
    }

    String messagesUrl() {
        return "https://graph.facebook.com/" + graphVersion + "/" + phoneNumberId + "/messages";
    }

    String mediaUrl() {
        return "https://graph.facebook.com/" + graphVersion + "/" + phoneNumberId + "/media";
    }
}
