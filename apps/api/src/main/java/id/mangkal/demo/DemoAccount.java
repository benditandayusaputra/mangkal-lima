package id.mangkal.demo;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(enumAsRef = true)
public enum DemoAccount {
    VENDOR,
    COMPANION,
    ADMIN
}
