package id.mangkal.data;

import id.mangkal.scoring.BaseScore;
import id.mangkal.scoring.BaseScoreCalculator;
import id.mangkal.scoring.DayType;
import id.mangkal.scoring.ProductType;
import id.mangkal.scoring.ScoreKey;
import id.mangkal.scoring.TimeProfiles;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.locks.ReentrantLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class BaseScoreJob {

    private static final Logger LOG = LoggerFactory.getLogger(BaseScoreJob.class);

    private final BaseScoreService service;
    private final NearbyPoiIndex index;
    private final ActiveModel model;
    private final ReentrantLock running = new ReentrantLock();

    BaseScoreJob(BaseScoreService service, NearbyPoiIndex index, ActiveModel model) {
        this.service = service;
        this.index = index;
        this.model = model;
    }

    @Scheduled(cron = "0 0 2 * * *", zone = "Asia/Jakarta")
    public void runNightly() {
        run();
    }

    public int run() {
        if (!running.tryLock()) {
            return 0;
        }
        try {
            List<ScoredCell> cells = service.loadCells(index);
            List<BaseScoreRow> rows = compute(cells);
            service.replace(model.version(), rows);
            LOG.info("Base scores for {}: {} rows from {} cells", model.version(), rows.size(), cells.size());
            return rows.size();
        } finally {
            running.unlock();
        }
    }

    private List<BaseScoreRow> compute(List<ScoredCell> cells) {
        BaseScoreCalculator calculator = model.baseScoreCalculator();
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<List<BaseScoreRow>>> perProduct = Arrays.stream(ProductType.values())
                    .map(product -> executor.submit(() -> computeProduct(calculator, product, cells)))
                    .toList();
            List<BaseScoreRow> rows = new ArrayList<>();
            perProduct.forEach(future -> rows.addAll(FutureResults.join(future)));
            return rows;
        }
    }

    private static List<BaseScoreRow> computeProduct(
            BaseScoreCalculator calculator, ProductType product, List<ScoredCell> cells) {
        List<BaseScoreRow> rows = new ArrayList<>();
        for (ScoredCell cell : cells) {
            for (DayType dayType : DayType.values()) {
                rows.addAll(computeHours(calculator, new ScoreKey(product, dayType, 0), cell));
            }
        }
        return rows;
    }

    private static List<BaseScoreRow> computeHours(BaseScoreCalculator calculator, ScoreKey day, ScoredCell cell) {
        List<BaseScoreRow> rows = new ArrayList<>();
        for (int hour = 0; hour < TimeProfiles.HOURS_PER_DAY; hour++) {
            ScoreKey key = new ScoreKey(day.product(), day.dayType(), hour);
            BaseScore score = calculator.score(key, cell.pois());
            if (score.demand() > 0 || score.competitors() > 0) {
                rows.add(new BaseScoreRow(cell.cell(), key, score));
            }
        }
        return rows;
    }
}
