package id.mangkal.common;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.net.URI;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("mangkal")
public record MangkalProperties(
        @NotBlank String appBaseUrl,
        @NotBlank String tileStyleUrl,
        @Valid @NotNull RateLimit rateLimit,
        @DefaultValue List<String> passkeyExtraOrigins,
        @Valid @NotNull ServiceArea serviceArea) {

    public record RateLimit(@Positive int generalPerMinute) {}

    public record ServiceArea(double west, double south, double east, double north) {

        public boolean contains(double lat, double lng) {
            return lat >= south && lat <= north && lng >= west && lng <= east;
        }
    }

    public String tileOrigin() {
        return originOf(tileStyleUrl);
    }

    public String passkeyRelyingPartyId() {
        return URI.create(appBaseUrl).getHost();
    }

    public Set<String> passkeyOrigins() {
        Set<String> origins = new LinkedHashSet<>();
        origins.add(originOf(appBaseUrl));
        origins.addAll(passkeyExtraOrigins);
        return Set.copyOf(origins);
    }

    private static String originOf(String url) {
        URI uri = URI.create(url);
        return uri.getScheme() + "://" + uri.getAuthority();
    }
}
