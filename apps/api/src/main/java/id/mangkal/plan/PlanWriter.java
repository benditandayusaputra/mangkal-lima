package id.mangkal.plan;

import id.mangkal.common.ErrorCode;
import id.mangkal.common.Ids;
import id.mangkal.common.Jakarta;
import id.mangkal.jobs.OutboxKeys;
import id.mangkal.jobs.OutboxQueue;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class PlanWriter {

    private static final String NO_FEASIBLE_PLAN = ErrorCode.NO_FEASIBLE_PLAN.name();

    private final PlanRepository plans;
    private final PlanStopWriter stops;
    private final KeptStopCopier copier;
    private final PlanNotifications notifications;
    private final OutboxQueue outbox;
    private final Clock clock;

    PlanWriter(
            PlanRepository plans,
            PlanStopWriter stops,
            KeptStopCopier copier,
            PlanNotifications notifications,
            OutboxQueue outbox,
            Clock clock) {
        this.plans = plans;
        this.stops = stops;
        this.copier = copier;
        this.notifications = notifications;
        this.outbox = outbox;
        this.clock = clock;
    }

    @Transactional
    PlanRow write(PlanDraft draft, String modelVersion) {
        PlanningVendor vendor = draft.vendor();
        plans.active(vendor.id(), draft.date()).ifPresent(this::supersede);
        PlanStatus status =
                draft.plan().isFeasible() || hasKept(draft.kept()) ? PlanStatus.ACTIVE : PlanStatus.CANCELLED;
        PlanRow plan = new PlanRow(
                Ids.newId(),
                vendor.id(),
                draft.date(),
                plans.nextVersion(vendor.id(), draft.date()),
                status,
                modelVersion,
                status == PlanStatus.CANCELLED ? NO_FEASIBLE_PLAN : draft.changeReason());
        plans.insert(plan, Jakarta.now(clock));
        List<UUID> keptIds = draft.kept() == null ? List.of() : draft.kept().stopIds();
        copier.copy(keptIds, plan.id());
        stops.insert(
                plan.id(),
                Stream.concat(draft.plan().main().stream(), draft.plan().backup().stream())
                        .toList(),
                keptIds.size());
        if (status == PlanStatus.ACTIVE) {
            List<StopRow> mainStops = plans.stops(plan.id()).stream()
                    .filter(stop -> stop.route() == StopRoute.MAIN)
                    .toList();
            outbox.enqueueAll(notifications.jobsFor(plan, vendor, mainStops, draft.change()));
        }
        return plan;
    }

    @Transactional
    DayMark markDay(PlanningVendor vendor, LocalDate date, PlanStatus status, String modelVersion) {
        Optional<PlanRow> latest = plans.latest(vendor.id(), date);
        if (latest.isPresent() && latest.get().status() == status) {
            return new DayMark(latest.get(), false);
        }
        if (latest.isPresent() && latest.get().status() == PlanStatus.ACTIVE) {
            plans.setStatus(latest.get().id(), status);
            outbox.cancelPending(OutboxKeys.PLAN, latest.get().id().toString());
            return new DayMark(plans.latest(vendor.id(), date).orElseThrow(), true);
        }
        return new DayMark(insertEmpty(vendor, date, status, modelVersion), true);
    }

    private PlanRow insertEmpty(PlanningVendor vendor, LocalDate date, PlanStatus status, String modelVersion) {
        PlanRow plan = new PlanRow(
                Ids.newId(), vendor.id(), date, plans.nextVersion(vendor.id(), date), status, modelVersion, null);
        plans.insert(plan, Jakarta.now(clock));
        return plan;
    }

    private void supersede(PlanRow plan) {
        plans.setStatus(plan.id(), PlanStatus.SUPERSEDED);
        outbox.cancelPending(OutboxKeys.PLAN, plan.id().toString());
    }

    private static boolean hasKept(PlanDraft.@Nullable Kept kept) {
        return kept != null && !kept.stopIds().isEmpty();
    }

    record DayMark(PlanRow plan, boolean isChanged) {}
}
