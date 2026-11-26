package id.mangkal.evaluation;

import id.mangkal.scoring.ProductType;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

public record AnalysisActionView(
        UUID id,
        UUID stopPointId,
        @Nullable ProductType product,
        AnalysisActionType action,
        @Nullable String note,
        OffsetDateTime createdAt,
        @Nullable OffsetDateTime revokedAt) {}
