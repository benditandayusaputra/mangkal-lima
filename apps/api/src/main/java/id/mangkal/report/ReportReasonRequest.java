package id.mangkal.report;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

public record ReportReasonRequest(
        @NotNull ReportReason reason,
        @Nullable @Size(max = 280) String note) {}
