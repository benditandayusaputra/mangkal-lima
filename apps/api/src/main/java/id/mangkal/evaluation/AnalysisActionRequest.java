package id.mangkal.evaluation;

import id.mangkal.scoring.ProductType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

public record AnalysisActionRequest(
        @NotNull UUID stopPointId,
        @Nullable ProductType product,
        @NotNull AnalysisActionType action,
        @Nullable @Size(max = 280) String note) {}
