package id.mangkal.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

record MapsLinkRequest(@NotBlank @Size(max = 2048) String url) {}
