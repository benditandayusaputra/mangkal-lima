package id.mangkal.report;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(enumAsRef = true)
public enum ReportReason {
    SEPI_ORANG,
    BANYAK_SAINGAN,
    HUJAN,
    DILARANG_ATAU_PUNGUTAN,
    TIDAK_SAMPAI,
    LAINNYA
}
