package id.mangkal.plan;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

record PlanDraft(
        PlanningVendor vendor,
        LocalDate date,
        ComposedPlan plan,
        PlanChange change,
        @Nullable String changeReason,
        @Nullable Kept kept) {

    record Kept(UUID fromPlanId, OffsetDateTime before, List<UUID> stopIds) {

        Kept {
            stopIds = List.copyOf(stopIds);
        }
    }
}
