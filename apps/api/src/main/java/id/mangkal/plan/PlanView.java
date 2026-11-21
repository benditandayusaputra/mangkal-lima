package id.mangkal.plan;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

public record PlanView(
        UUID planId,
        LocalDate date,
        int version,
        PlanStatus status,
        @Nullable String changeReason,
        boolean audioAvailable,
        List<PlanStopView> stops,
        @Nullable BackupStopView backupFirstStop) {}
