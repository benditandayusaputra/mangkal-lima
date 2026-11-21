package id.mangkal.report;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record ReportRequest(
        @NotNull UUID planStopId, @NotNull ReportValue value) {}
