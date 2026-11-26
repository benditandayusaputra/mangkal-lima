package id.mangkal.voice;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;
import org.jspecify.annotations.Nullable;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;

final class GoogleAccessTokens {

    private static final String SCOPE = "https://www.googleapis.com/auth/cloud-platform";
    private static final Duration LIFETIME = Duration.ofMinutes(55);
    private static final Base64.Encoder URL_ENCODER = Base64.getUrlEncoder().withoutPadding();

    private final ServiceAccount account;
    private final RestClient http;
    private final JsonMapper json;
    private final Clock clock;
    private final ReentrantLock lock = new ReentrantLock();
    private @Nullable String token;
    private Instant expiresAt = Instant.EPOCH;

    GoogleAccessTokens(Path credentials, RestClient http, JsonMapper json, Clock clock) {
        this.http = http;
        this.json = json;
        this.clock = clock;
        try {
            this.account = json.readValue(Files.readString(credentials, StandardCharsets.UTF_8), ServiceAccount.class);
        } catch (IOException exception) {
            throw new UncheckedIOException("Google credentials could not be read", exception);
        }
    }

    String current() {
        lock.lock();
        try {
            String cached = token;
            if (cached != null && clock.instant().isBefore(expiresAt)) {
                return cached;
            }
            String fresh = exchange();
            token = fresh;
            expiresAt = clock.instant().plus(LIFETIME);
            return fresh;
        } finally {
            lock.unlock();
        }
    }

    private String exchange() {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "urn:ietf:params:oauth:grant-type:jwt-bearer");
        form.add("assertion", assertion());
        TokenResponse response = http.post()
                .uri(account.tokenUri())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(TokenResponse.class);
        if (response == null) {
            throw new IllegalStateException("Google token endpoint returned no body");
        }
        return response.accessToken();
    }

    private String assertion() {
        long issuedAt = clock.instant().getEpochSecond();
        String header = encode(Map.of("alg", "RS256", "typ", "JWT"));
        String claims = encode(Map.of(
                "iss",
                account.clientEmail(),
                "scope",
                SCOPE,
                "aud",
                account.tokenUri(),
                "iat",
                issuedAt,
                "exp",
                issuedAt + Duration.ofHours(1).toSeconds()));
        String unsigned = header + "." + claims;
        return unsigned + "." + URL_ENCODER.encodeToString(sign(unsigned.getBytes(StandardCharsets.US_ASCII)));
    }

    private byte[] sign(byte[] content) {
        try {
            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initSign(privateKey());
            signature.update(content);
            return signature.sign();
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Google credentials could not sign the token request", exception);
        }
    }

    private PrivateKey privateKey() throws GeneralSecurityException {
        String pem = account.privateKey()
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replaceAll("\\s", "");
        return KeyFactory.getInstance("RSA")
                .generatePrivate(new PKCS8EncodedKeySpec(Base64.getDecoder().decode(pem)));
    }

    private String encode(Map<String, Object> value) {
        return URL_ENCODER.encodeToString(json.writeValueAsBytes(value));
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record ServiceAccount(
            @JsonProperty("client_email") String clientEmail,
            @JsonProperty("private_key") String privateKey,
            @JsonProperty("token_uri") String tokenUri) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    record TokenResponse(@JsonProperty("access_token") String accessToken) {}
}
