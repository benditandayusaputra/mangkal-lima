package id.mangkal.voice;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.nio.file.Path;
import java.time.Clock;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import tools.jackson.databind.json.JsonMapper;

@Component
class GoogleTextToSpeech implements SpeechSynthesizer {

    private static final Logger LOG = LoggerFactory.getLogger(GoogleTextToSpeech.class);
    private static final String SYNTHESIZE_URL = "https://texttospeech.googleapis.com/v1/text:synthesize";

    private final RestClient http;
    private final @Nullable GoogleAccessTokens tokens;

    GoogleTextToSpeech(TtsProperties properties, RestClient http, JsonMapper json, Clock clock) {
        this.http = http;
        this.tokens = properties.isConfigured()
                ? new GoogleAccessTokens(Path.of(properties.credentialsFile()), http, json, clock)
                : null;
    }

    @Override
    public Optional<byte[]> synthesize(String text) {
        GoogleAccessTokens credentials = tokens;
        if (credentials == null) {
            return Optional.empty();
        }
        try {
            SynthesisResponse response = http.post()
                    .uri(SYNTHESIZE_URL)
                    .headers(headers -> headers.setBearerAuth(credentials.current()))
                    .body(Map.of(
                            "input", Map.of("text", text),
                            "voice", Map.of("languageCode", "id-ID"),
                            "audioConfig", Map.of("audioEncoding", "OGG_OPUS")))
                    .retrieve()
                    .body(SynthesisResponse.class);
            return Optional.ofNullable(response).map(body -> Base64.getDecoder().decode(body.audioContent()));
        } catch (RestClientException | IllegalStateException exception) {
            LOG.warn("Text-to-speech unavailable: {}", exception.getMessage());
            return Optional.empty();
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record SynthesisResponse(String audioContent) {}
}
