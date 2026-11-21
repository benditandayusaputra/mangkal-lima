package id.mangkal.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PasskeyLabelRequest(@NotBlank @Size(max = 40) String label) {}
