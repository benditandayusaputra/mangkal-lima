package id.mangkal.data;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("mangkal.seed")
record SeedProperties(boolean onStart, @NotBlank String directory) {}
