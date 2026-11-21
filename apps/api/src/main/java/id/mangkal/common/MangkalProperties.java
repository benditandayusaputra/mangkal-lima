package id.mangkal.common;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.net.URI;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("mangkal")
public record MangkalProperties(
        @NotBlank String appBaseUrl,
        @NotBlank String tileStyleUrl,
        @Valid @NotNull RateLimit rateLimit) {

    public record RateLimit(@Positive int generalPerMinute) {}

    public String tileOrigin() {
        URI tile = URI.create(tileStyleUrl);
        return tile.getScheme() + "://" + tile.getAuthority();
    }
}
