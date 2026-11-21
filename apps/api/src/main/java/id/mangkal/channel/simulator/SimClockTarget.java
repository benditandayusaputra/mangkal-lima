package id.mangkal.channel.simulator;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(enumAsRef = true)
public enum SimClockTarget {
    MORNING,
    NEXT_MOVE,
    STOP_END
}
