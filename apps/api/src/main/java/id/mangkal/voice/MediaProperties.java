package id.mangkal.voice;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("mangkal.media")
record MediaProperties(
        @NotBlank String signingKey, @NotBlank String directory) {}
