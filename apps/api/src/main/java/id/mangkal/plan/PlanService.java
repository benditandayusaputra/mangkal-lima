package id.mangkal.plan;

import id.mangkal.common.ApiException;
import id.mangkal.common.Jakarta;
import id.mangkal.common.WorkDays;
import id.mangkal.data.ActiveModel;
import id.mangkal.data.ModelVersionRegistry;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class PlanService {

    private final PlanRepository plans;
    private final PlanComposer composer;
    private final PlanWriter writer;
    private final PlanQueryService queries;
    private final ModelVersionRegistry versions;
    private final ActiveModel model;
    private final TransactionTemplate discarded;
    private final Clock clock;

    PlanService(
            PlanRepository plans,
            PlanComposer composer,
            PlanWriter writer,
            PlanQueryService queries,
            ModelVersionRegistry versions,
            ActiveModel model,
            PlatformTransactionManager transactions,
            Clock clock) {
        this.plans = plans;
        this.composer = composer;
        this.writer = writer;
        this.queries = queries;
        this.versions = versions;
        this.model = model;
        this.discarded = new TransactionTemplate(transactions);
        this.clock = clock;
    }

    public Optional<PlanView> generateIfMissing(UUID vendorId, LocalDate date) {
        PlanningVendor vendor = plans.vendor(vendorId).orElseThrow(ApiException::notFound);
        if (!WorkDays.includes(vendor.workDays(), date.getDayOfWeek()) || plans.exists(vendorId, date)) {
            return queries.find(vendorId, date);
        }
        return Optional.of(generate(vendor, date));
    }

    public Optional<PlanView> restartIfStopped(UUID vendorId, LocalDate date) {
        PlanningVendor vendor = plans.vendor(vendorId).orElseThrow(ApiException::notFound);
        boolean isStopped = plans.latest(vendorId, date)
                .map(plan -> plan.status() == PlanStatus.DAY_OFF || plan.status() == PlanStatus.SOLD_OUT)
                .orElse(false);
        return isStopped ? Optional.of(generate(vendor, date)) : generateIfMissing(vendorId, date);
    }

    private PlanView generate(PlanningVendor vendor, LocalDate date) {
        WorkWindow window = windowOf(vendor, date).startingAt(Jakarta.now(clock));
        String version = versions.scoredVersion();
        ComposedPlan composed = composer.compose(
                new ComposeRequest(
                        vendor,
                        window,
                        vendor.home(),
                        model.vehicle(vendor.vehicle()).maxStops()),
                version);
        PlanRow plan = writer.write(new PlanDraft(vendor, date, composed, PlanChange.INITIAL, null, null), version);
        return queries.toView(plan);
    }

    public Optional<PlanView> preview(UUID vendorId, LocalDate date) {
        Optional<PlanView> plan = discarded.execute(status -> {
            status.setRollbackOnly();
            return generateIfMissing(vendorId, date);
        });
        return plan == null ? Optional.empty() : plan;
    }

    public LocalDate currentDate(UUID vendorId) {
        OffsetDateTime now = Jakarta.now(clock);
        return plans.vendor(vendorId)
                .filter(vendor -> isOvernight(vendor) && now.toLocalTime().isBefore(vendor.workEnd()))
                .map(vendor -> now.toLocalDate().minusDays(1))
                .orElse(now.toLocalDate());
    }

    public DayResult dayOff(UUID vendorId) {
        return markDay(vendorId, PlanStatus.DAY_OFF);
    }

    public DayResult soldOut(UUID vendorId) {
        return markDay(vendorId, PlanStatus.SOLD_OUT);
    }

    WorkWindow windowOf(PlanningVendor vendor, LocalDate date) {
        return WorkWindow.of(
                date,
                vendor.workStart(),
                vendor.workEnd(),
                new WorkWindow.SlotRules(
                        model.planner().slotMinutes(), model.planner().maxSlots()));
    }

    private DayResult markDay(UUID vendorId, PlanStatus status) {
        PlanningVendor vendor = plans.vendor(vendorId).orElseThrow(ApiException::notFound);
        PlanWriter.DayMark mark = writer.markDay(vendor, currentDate(vendorId), status, versions.scoredVersion());
        return new DayResult(queries.toView(mark.plan()), mark.isChanged());
    }

    private static boolean isOvernight(PlanningVendor vendor) {
        LocalTime start = vendor.workStart();
        return !vendor.workEnd().isAfter(start);
    }
}
