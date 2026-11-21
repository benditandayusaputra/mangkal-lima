package id.mangkal.geo;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(enumAsRef = true)
public enum StopPointKind {
    JALAN_LINGKUNGAN,
    LOKBIN,
    LOKSEM,
    TITIK_MITRA
}
