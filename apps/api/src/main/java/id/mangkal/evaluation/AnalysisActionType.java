package id.mangkal.evaluation;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(enumAsRef = true)
public enum AnalysisActionType {
    TURUNKAN_PRIORITAS,
    TANDAI_SAINGAN,
    USULKAN_ZONA,
    ABAIKAN
}
