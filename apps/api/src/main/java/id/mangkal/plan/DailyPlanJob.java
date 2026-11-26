package id.mangkal.plan;

import id.mangkal.common.Jakarta;
import id.mangkal.common.WorkDays;
import id.mangkal.planner.FairnessOrder;
import id.mangkal.scoring.ProductType;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class DailyPlanJob {

    private static final Logger LOG = LoggerFactory.getLogger(DailyPlanJob.class);

    private final PlanRepository plans;
    private final PlanService planService;
    private final Clock clock;

    DailyPlanJob(PlanRepository plans, PlanService planService, Clock clock) {
        this.plans = plans;
        this.planService = planService;
        this.clock = clock;
    }

    @Scheduled(cron = "0 30 4 * * *", zone = "Asia/Jakarta")
    public void runMorning() {
        run(Jakarta.today(clock));
    }

    public int run(LocalDate date) {
        Map<ProductType, List<PlanningVendor>> byProduct = plans.activeVendors().stream()
                .filter(vendor -> WorkDays.includes(vendor.workDays(), date.getDayOfWeek()))
                .sorted(Comparator.comparingLong(vendor -> FairnessOrder.key(vendor.id(), date)))
                .collect(Collectors.groupingBy(PlanningVendor::product));
        AtomicInteger generated = new AtomicInteger();
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            byProduct.values().forEach(vendors -> executor.execute(() -> planInOrder(vendors, date, generated)));
        }
        LOG.info("Daily plans for {}: {} generated", date, generated.get());
        return generated.get();
    }

    private void planInOrder(List<PlanningVendor> vendors, LocalDate date, AtomicInteger generated) {
        for (PlanningVendor vendor : vendors) {
            try {
                planService.generateIfMissing(vendor.id(), date).ifPresent(plan -> generated.incrementAndGet());
            } catch (RuntimeException exception) {
                LOG.error("Daily plan failed for vendor {}", vendor.id(), exception);
            }
        }
    }
}
