package id.mangkal.conversation;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(enumAsRef = true)
public enum ChatMessageKind {
    TEXT,
    BUTTONS,
    AUDIO,
    LOCATION,
    LOCATION_REQUEST,
    TEMPLATE
}
