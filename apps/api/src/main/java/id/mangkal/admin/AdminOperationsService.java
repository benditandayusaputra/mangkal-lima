package id.mangkal.admin;

import id.mangkal.common.AuditLog;
import id.mangkal.common.AuditLog.AuditEntry;
import id.mangkal.common.Jakarta;
import id.mangkal.data.ActiveModel;
import id.mangkal.plan.ReplanQueue;
import id.mangkal.plan.ReplanRequest;
import id.mangkal.plan.ReplanResult;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class AdminOperationsService {

    private static final String OK = "OK";
    private static final String MISSING = "BELUM_ADA";

    private final MetricsRepository metrics;
    private final ReplanQueue replans;
    private final ActiveModel model;
    private final AuditLog audit;
    private final Clock clock;

    AdminOperationsService(
            MetricsRepository metrics, ReplanQueue replans, ActiveModel model, AuditLog audit, Clock clock) {
        this.metrics = metrics;
        this.replans = replans;
        this.model = model;
        this.audit = audit;
        this.clock = clock;
    }

    @Transactional
    ReplanResult replan(UUID actorId, ReplanRequest request) {
        ReplanResult result = replans.queue(request);
        audit.record(AuditEntry.of(actorId, "REPLAN_REQUESTED", "daily_plans", null)
                .with(Map.of("scope", request.scope().name(), "queued", result.queued())));
        return result;
    }

    @Transactional(readOnly = true)
    AdminMetrics metrics() {
        LocalDate today = Jakarta.today(clock);
        OffsetDateTime startOfDay = Jakarta.at(today, LocalTime.MIDNIGHT);
        return new AdminMetrics(
                metrics.activeVendors(),
                metrics.reportsSince(startOfDay),
                metrics.messagesSentSince(startOfDay),
                metrics.latestMetric("M1").orElse(null),
                metrics.latestMetric("M2").orElse(null),
                jobs(today));
    }

    private List<JobStatusView> jobs(LocalDate today) {
        return List.of(
                new JobStatusView("BASE_SCORE", null, metrics.hasBaseScores(model.version()) ? OK : MISSING),
                new JobStatusView(
                        "DAILY_PLAN",
                        metrics.lastPlanGenerated(today).orElse(null),
                        metrics.lastPlanGenerated(today).isPresent() ? OK : MISSING),
                new JobStatusView(
                        "WEATHER",
                        metrics.lastWeatherFetch().orElse(null),
                        metrics.lastWeatherFetch().isPresent() ? OK : MISSING),
                new JobStatusView(
                        "OUTBOX",
                        null,
                        "PENDING " + metrics.outbox("PENDING") + ", FAILED " + metrics.outbox("FAILED")));
    }
}
