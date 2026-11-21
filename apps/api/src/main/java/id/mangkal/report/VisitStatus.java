package id.mangkal.report;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(enumAsRef = true)
public enum VisitStatus {
    DIDATANGI,
    TIDAK_DIDATANGI,
    TIDAK_DIKETAHUI,
    DI_LUAR_JADWAL
}
