package id.mangkal.channel.simulator;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(enumAsRef = true)
public enum SimInputType {
    BUTTON,
    TEXT,
    LOCATION,
    VOICE_SAMPLE
}
