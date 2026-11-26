package id.mangkal.evaluation;

import id.mangkal.scoring.ProductType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

public record AnalysisQuery(
        @NotNull LocalDate from,
        @NotNull LocalDate to,
        @Nullable ProductType product,
        @Nullable @Size(max = 80) String area) {}
