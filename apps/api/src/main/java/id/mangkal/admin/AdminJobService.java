package id.mangkal.admin;

import id.mangkal.common.AuditLog;
import id.mangkal.common.AuditLog.AuditEntry;
import id.mangkal.common.Jakarta;
import id.mangkal.data.BaseScoreJob;
import id.mangkal.map.HeatLayerService;
import id.mangkal.plan.DailyPlanJob;
import id.mangkal.report.QualityService;
import id.mangkal.weather.WeatherJob;
import java.time.Clock;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.stereotype.Service;

@Service
class AdminJobService implements DisposableBean {

    private static final Logger LOG = LoggerFactory.getLogger(AdminJobService.class);
    private static final String STARTED = "STARTED";

    private final BaseScoreJob baseScores;
    private final DailyPlanJob dailyPlans;
    private final WeatherJob weather;
    private final QualityService quality;
    private final HeatLayerService heat;
    private final AuditLog audit;
    private final Clock clock;
    private final ExecutorService workers = Executors.newVirtualThreadPerTaskExecutor();

    AdminJobService(
            BaseScoreJob baseScores,
            DailyPlanJob dailyPlans,
            WeatherJob weather,
            QualityService quality,
            HeatLayerService heat,
            AuditLog audit,
            Clock clock) {
        this.baseScores = baseScores;
        this.dailyPlans = dailyPlans;
        this.weather = weather;
        this.quality = quality;
        this.heat = heat;
        this.audit = audit;
        this.clock = clock;
    }

    JobStatusView start(UUID actorId, AdminJob job) {
        audit.record(AuditEntry.of(actorId, "JOB_TRIGGERED", "jobs", job.name()));
        workers.execute(() -> runSafely(job));
        return new JobStatusView(job.name(), Jakarta.now(clock), STARTED);
    }

    @Override
    public void destroy() {
        workers.close();
    }

    private void runSafely(AdminJob job) {
        try {
            run(job);
        } catch (RuntimeException exception) {
            LOG.error("Admin triggered job {} failed", job, exception);
        }
    }

    private void run(AdminJob job) {
        switch (job) {
            case BASE_SCORES -> {
                baseScores.run();
                heat.evictAll();
            }
            case DAILY_PLANS -> dailyPlans.run(Jakarta.today(clock));
            case WEATHER -> weather.refresh();
            case QUALITY -> quality.recomputeAll();
        }
    }
}
