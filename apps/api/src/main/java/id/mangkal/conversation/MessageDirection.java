package id.mangkal.conversation;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(enumAsRef = true)
public enum MessageDirection {
    IN,
    OUT
}
