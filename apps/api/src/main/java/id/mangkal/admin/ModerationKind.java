package id.mangkal.admin;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(enumAsRef = true)
public enum ModerationKind {
    ZONE_REPORT,
    FLAGGED_REPORT
}
