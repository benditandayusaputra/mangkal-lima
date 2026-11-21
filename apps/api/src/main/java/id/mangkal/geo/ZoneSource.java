package id.mangkal.geo;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(enumAsRef = true)
public enum ZoneSource {
    OSM,
    ADMIN,
    REPORT
}
