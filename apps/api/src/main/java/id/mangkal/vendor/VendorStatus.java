package id.mangkal.vendor;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(enumAsRef = true)
public enum VendorStatus {
    ACTIVE,
    PAUSED,
    DELETED
}
