package id.mangkal.plan;

import id.mangkal.common.Jakarta;
import id.mangkal.data.ActiveModel;
import id.mangkal.data.ModelVersionRegistry;
import id.mangkal.geo.GeoPoint;
import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;

@Service
public class ReplanService {

    private static final Locale INDONESIAN = Locale.forLanguageTag("id");

    private final PlanRepository plans;
    private final PlanService planService;
    private final PlanComposer composer;
    private final PlanWriter writer;
    private final ModelVersionRegistry versions;
    private final ActiveModel model;
    private final MessageSource messages;
    private final Clock clock;

    ReplanService(
            PlanRepository plans,
            PlanService planService,
            PlanComposer composer,
            PlanWriter writer,
            ModelVersionRegistry versions,
            ActiveModel model,
            MessageSource messages,
            Clock clock) {
        this.plans = plans;
        this.planService = planService;
        this.composer = composer;
        this.writer = writer;
        this.versions = versions;
        this.model = model;
        this.messages = messages;
        this.clock = clock;
    }

    public Optional<UUID> replan(UUID vendorId, PlanChange change) {
        Optional<PlanningVendor> vendor = plans.vendor(vendorId);
        LocalDate date = planService.currentDate(vendorId);
        Optional<PlanRow> active = plans.active(vendorId, date);
        if (vendor.isEmpty() || active.isEmpty()) {
            return Optional.empty();
        }
        OffsetDateTime now = Jakarta.now(clock);
        List<StopRow> kept = plans.stops(active.get().id()).stream()
                .filter(stop ->
                        stop.route() == StopRoute.MAIN && !stop.startsAt().isAfter(now))
                .toList();
        int remainingStops = model.vehicle(vendor.get().vehicle()).maxStops() - kept.size();
        if (remainingStops <= 0) {
            return Optional.empty();
        }
        return Optional.of(rewrite(new Rewrite(vendor.get(), active.get(), kept, remainingStops), change, now));
    }

    private UUID rewrite(Rewrite rewrite, PlanChange change, OffsetDateTime now) {
        Optional<StopRow> last = rewrite.kept().stream().reduce((first, second) -> second);
        OffsetDateTime from = last.map(StopRow::endsAt).filter(now::isBefore).orElse(now);
        GeoPoint startPoint =
                last.map(StopRow::location).orElse(rewrite.vendor().home());
        WorkWindow window =
                planService.windowOf(rewrite.vendor(), rewrite.plan().date()).startingAt(from);
        String version = versions.scoredVersion();
        ComposedPlan composed = composer.compose(
                new ComposeRequest(rewrite.vendor(), window, startPoint, rewrite.remainingStops()), version);
        PlanDraft.Kept kept = new PlanDraft.Kept(
                rewrite.plan().id(),
                now,
                rewrite.kept().stream().map(StopRow::id).toList());
        PlanDraft draft =
                new PlanDraft(rewrite.vendor(), rewrite.plan().date(), composed, change, reasonOf(change), kept);
        return writer.write(draft, version).id();
    }

    private String reasonOf(PlanChange change) {
        return messages.getMessage("plan.change." + change.name(), null, INDONESIAN);
    }

    private record Rewrite(PlanningVendor vendor, PlanRow plan, List<StopRow> kept, int remainingStops) {

        Rewrite {
            kept = List.copyOf(kept);
        }
    }
}
