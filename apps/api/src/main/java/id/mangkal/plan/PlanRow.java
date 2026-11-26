package id.mangkal.plan;

import java.time.LocalDate;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

record PlanRow(
        UUID id,
        UUID vendorId,
        LocalDate date,
        int version,
        PlanStatus status,
        String modelVersion,
        @Nullable String changeReason) {}
