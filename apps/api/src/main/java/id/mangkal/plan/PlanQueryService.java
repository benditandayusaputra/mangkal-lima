package id.mangkal.plan;

import id.mangkal.common.ApiException;
import id.mangkal.common.Jakarta;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlanQueryService {

    private final PlanRepository plans;
    private final PlanViewRepository views;
    private final Clock clock;

    PlanQueryService(PlanRepository plans, PlanViewRepository views, Clock clock) {
        this.plans = plans;
        this.views = views;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public Optional<PlanView> find(UUID vendorId, LocalDate date) {
        return plans.latest(vendorId, date).map(this::toView);
    }

    @Transactional(readOnly = true)
    public PlanView require(UUID vendorId, LocalDate date) {
        return find(vendorId, date).orElseThrow(ApiException::notFound);
    }

    @Transactional(readOnly = true)
    public Optional<UUID> activePlanId(UUID vendorId, LocalDate date) {
        return plans.active(vendorId, date).map(PlanRow::id);
    }

    @Transactional(readOnly = true)
    public Optional<PlanView> byId(UUID planId) {
        return plans.byId(planId).map(this::toView);
    }

    @Transactional(readOnly = true)
    public List<PlannedStopTime> timeline(UUID planId) {
        return views.timeline(planId);
    }

    @Transactional(readOnly = true)
    public Optional<PlannedStopTime> stop(UUID stopId) {
        return views.stop(stopId);
    }

    PlanView toView(PlanRow plan) {
        return PlanViewMapper.toView(
                plan, plans.stops(plan.id()), views.reports(plan.id()), views.hasAudio(plan.id(), Jakarta.now(clock)));
    }
}
