package id.mangkal.common;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.jspecify.annotations.Nullable;

public record PageQuery(
        @Nullable @Min(0) Integer page,
        @Nullable @Min(1) @Max(100) Integer size) {}
