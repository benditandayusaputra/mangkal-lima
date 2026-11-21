package id.mangkal.plan;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(enumAsRef = true)
public enum Confidence {
    PERKIRAAN,
    DIDUKUNG_LAPORAN
}
