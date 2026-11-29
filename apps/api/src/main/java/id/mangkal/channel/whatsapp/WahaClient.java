package id.mangkal.channel.whatsapp;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import id.mangkal.conversation.OutgoingMessage;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
class WahaClient {

    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(5);
    private static final Duration READ_TIMEOUT = Duration.ofSeconds(30);
    private static final String API_KEY_HEADER = "X-Api-Key";
    private static final String VOICE_TYPE = "audio/ogg; codecs=opus";
    private static final String VOICE_FILE = "jadwal.ogg";

    private final WahaProperties properties;
    private final RestClient http;

    WahaClient(WahaProperties properties) {
        this.properties = properties;
        HttpClient client = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(CONNECT_TIMEOUT)
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(client);
        factory.setReadTimeout(READ_TIMEOUT);
        this.http = RestClient.builder().requestFactory(factory).build();
    }

    Optional<String> sendText(String chatId, String text) {
        return post("/api/sendText", Map.of("session", properties.session(), "chatId", chatId, "text", text));
    }

    Optional<String> sendLocation(String chatId, OutgoingMessage.Location location) {
        return post(
                "/api/sendLocation",
                Map.of(
                        "session", properties.session(),
                        "chatId", chatId,
                        "latitude", location.point().lat(),
                        "longitude", location.point().lng(),
                        "title", location.label()));
    }

    Optional<String> sendVoice(String chatId, byte[] ogg) {
        Map<String, Object> file = Map.of(
                "mimetype",
                VOICE_TYPE,
                "filename",
                VOICE_FILE,
                "data",
                Base64.getEncoder().encodeToString(ogg));
        return post(
                "/api/sendVoice",
                Map.of("session", properties.session(), "chatId", chatId, "file", file, "convert", false));
    }

    Optional<String> phoneOfLid(String lid) {
        LidMapping mapping = http.get()
                .uri(properties.baseUrl() + "/api/{session}/lids/{lid}", properties.session(), lid)
                .header(API_KEY_HEADER, properties.apiKey())
                .retrieve()
                .body(LidMapping.class);
        return mapping == null ? Optional.empty() : Optional.ofNullable(mapping.pn());
    }

    private Optional<String> post(String path, Map<String, Object> body) {
        SentMessage sent = http.post()
                .uri(properties.baseUrl() + path)
                .header(API_KEY_HEADER, properties.apiKey())
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(SentMessage.class);
        return sent == null ? Optional.empty() : Optional.ofNullable(sent.id());
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record SentMessage(@Nullable String id) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    record LidMapping(@Nullable String pn) {}
}
