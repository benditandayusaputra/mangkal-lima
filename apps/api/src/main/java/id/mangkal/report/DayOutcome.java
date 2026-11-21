package id.mangkal.report;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(enumAsRef = true)
public enum DayOutcome {
    LEBIH_LAKU,
    SAMA,
    KURANG_LAKU
}
