package id.mangkal.auth;

import id.mangkal.common.Patterns;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record LinkConsumeRequest(
        @NotBlank @Pattern(regexp = Patterns.LOGIN_TOKEN) String token) {}
