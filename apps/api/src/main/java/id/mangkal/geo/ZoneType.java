package id.mangkal.geo;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(enumAsRef = true)
public enum ZoneType {
    LARANGAN,
    KORIDOR_PENERTIBAN,
    LAPORAN_BERTUAN
}
