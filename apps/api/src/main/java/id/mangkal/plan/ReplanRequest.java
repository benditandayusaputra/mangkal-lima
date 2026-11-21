package id.mangkal.plan;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

public record ReplanRequest(
        @NotNull ReplanScope scope,
        @Nullable UUID vendorId,
        @Nullable @Size(max = 80) String area) {}
