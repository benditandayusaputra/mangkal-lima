package id.mangkal.channel.whatsapp;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import id.mangkal.conversation.ChannelKind;
import id.mangkal.conversation.ConversationRef;
import id.mangkal.conversation.MessagingChannel;
import id.mangkal.conversation.OutgoingMessage;
import id.mangkal.voice.AudioMedia;
import id.mangkal.voice.AudioService;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

@Component
@ConditionalOnProperty(name = "mangkal.whatsapp.provider", havingValue = "meta", matchIfMissing = true)
class WhatsAppChannel implements MessagingChannel {

    private static final String OGG = "audio/ogg";

    private final WhatsAppProperties properties;
    private final RestClient http;
    private final AudioService audio;

    WhatsAppChannel(WhatsAppProperties properties, RestClient http, AudioService audio) {
        this.properties = properties;
        this.http = http;
        this.audio = audio;
    }

    @Override
    public ChannelKind kind() {
        return ChannelKind.WHATSAPP;
    }

    @Override
    public boolean isAvailable() {
        return properties.canSend();
    }

    @Override
    public Optional<String> deliver(ConversationRef conversation, OutgoingMessage message) {
        String to = conversation.externalId().replace("+", "");
        Map<String, Object> payload = switch (message) {
            case OutgoingMessage.Text text -> WhatsAppPayloads.text(to, text.text());
            case OutgoingMessage.Buttons buttons -> WhatsAppPayloads.buttons(to, buttons);
            case OutgoingMessage.Audio voice -> WhatsAppPayloads.audio(to, mediaIdFor(voice));
            case OutgoingMessage.Location location -> WhatsAppPayloads.location(to, location);
            case OutgoingMessage.LocationRequest request -> WhatsAppPayloads.locationRequest(to, request.text());
            case OutgoingMessage.Template template -> WhatsAppPayloads.template(to, template);
        };
        SendResponse response = http.post()
                .uri(properties.messagesUrl())
                .headers(headers -> headers.setBearerAuth(properties.accessToken()))
                .contentType(MediaType.APPLICATION_JSON)
                .body(payload)
                .retrieve()
                .body(SendResponse.class);
        return Optional.ofNullable(response).flatMap(SendResponse::firstId);
    }

    private String mediaIdFor(OutgoingMessage.Audio voice) {
        AudioMedia media = audio.media(voice.planId())
                .orElseThrow(() -> new IllegalStateException("Audio for plan is no longer available"));
        String cached = media.providerMediaId();
        if (cached != null) {
            return cached;
        }
        String uploaded = upload(media.bytes());
        audio.rememberProviderMedia(media.assetId(), uploaded);
        return uploaded;
    }

    private String upload(byte[] bytes) {
        MultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
        form.add("messaging_product", "whatsapp");
        form.add("type", OGG);
        form.add("file", new ByteArrayResource(bytes) {
            @Override
            public String getFilename() {
                return "jadwal.ogg";
            }
        });
        UploadResponse response = http.post()
                .uri(properties.mediaUrl())
                .headers(headers -> headers.setBearerAuth(properties.accessToken()))
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(form)
                .retrieve()
                .body(UploadResponse.class);
        if (response == null) {
            throw new IllegalStateException("WhatsApp media upload returned no body");
        }
        return response.id();
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record SendResponse(@Nullable List<SentMessage> messages) {

        Optional<String> firstId() {
            List<SentMessage> sent = messages;
            return sent == null || sent.isEmpty()
                    ? Optional.empty()
                    : Optional.of(sent.get(0).id());
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record SentMessage(String id) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    record UploadResponse(String id) {}
}
