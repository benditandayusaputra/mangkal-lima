package id.mangkal.evaluation;

import id.mangkal.common.ApiException;
import id.mangkal.common.Ids;
import id.mangkal.common.ImportResult;
import id.mangkal.common.Jakarta;
import id.mangkal.data.ModelVersionRegistry;
import id.mangkal.evaluation.InterviewParser.ParsedInterviews;
import id.mangkal.evaluation.InterviewRepository.StoredInterview;
import id.mangkal.geo.H3Grid;
import id.mangkal.map.HeatLayerService;
import id.mangkal.scoring.DayTypes;
import java.io.Reader;
import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.function.ToDoubleFunction;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

@Service
public class EvaluationService {

    private static final int RANDOM_TRIALS = 1000;
    private static final long RANDOM_SEED = 20_261_122L;

    private final InterviewRepository interviews;
    private final HeatLayerService heat;
    private final ModelVersionRegistry versions;
    private final H3Grid grid;
    private final JsonMapper json;
    private final Clock clock;

    EvaluationService(
            InterviewRepository interviews,
            HeatLayerService heat,
            ModelVersionRegistry versions,
            H3Grid grid,
            JsonMapper json,
            Clock clock) {
        this.interviews = interviews;
        this.heat = heat;
        this.versions = versions;
        this.grid = grid;
        this.json = json;
        this.clock = clock;
    }

    @Transactional
    public ImportResult importInterviews(Reader csv) {
        ParsedInterviews parsed = InterviewParser.parse(csv);
        if (!parsed.problems().isEmpty()) {
            return new ImportResult(0, parsed.problems());
        }
        interviews.insert(
                parsed.rows(),
                parsed.rows().stream().map(row -> grid.cellOf(row.spot())).toList());
        return new ImportResult(parsed.rows().size(), List.of());
    }

    @Transactional
    public EvalRunView run() {
        List<StoredInterview> all = interviews.all();
        if (all.isEmpty()) {
            throw ApiException.invalid("interviews", "Belum ada data wawancara");
        }
        Map<String, List<StoredInterview>> byRespondent =
                all.stream().collect(Collectors.groupingBy(StoredInterview::respondentCode));
        Map<String, Double> metrics = new LinkedHashMap<>();
        metrics.put("M1", hitRate(byRespondent, this::modelScore));
        metrics.put("M1_RANDOM", randomHitRate(byRespondent));
        metrics.put("M1_POI_DENSITY", hitRate(byRespondent, StoredInterview::poiCount));
        metrics.put("M2", spearman(all, this::modelScore));
        metrics.put("M2_POI_DENSITY", spearman(all, StoredInterview::poiCount));
        metrics.put("INTERVIEWS", (double) all.size());
        UUID id = Ids.newId();
        String version = versions.scoredVersion();
        interviews.saveRun(id, version, json.writeValueAsString(metrics));
        return new EvalRunView(id, version, metrics, Jakarta.now(clock));
    }

    private double modelScore(StoredInterview interview) {
        return heat.percentile(
                interview.product(),
                DayTypes.of(interview.interviewedOn(), false, false),
                interview.hourFrom(),
                interview.cell());
    }

    private static double hitRate(
            Map<String, List<StoredInterview>> byRespondent, ToDoubleFunction<StoredInterview> score) {
        return byRespondent.values().stream()
                .mapToDouble(spots -> RankMetrics.isTopHit(
                                labels(spots), spots.stream().mapToDouble(score).toArray())
                        ? 1
                        : 0)
                .average()
                .orElse(0);
    }

    private static double randomHitRate(Map<String, List<StoredInterview>> byRespondent) {
        Random random = new Random(RANDOM_SEED);
        double total = 0;
        for (int trial = 0; trial < RANDOM_TRIALS; trial++) {
            total += hitRate(byRespondent, spot -> random.nextDouble());
        }
        return total / RANDOM_TRIALS;
    }

    private static double spearman(List<StoredInterview> all, ToDoubleFunction<StoredInterview> score) {
        return RankMetrics.spearman(
                all.stream().mapToDouble(score).toArray(),
                all.stream().mapToDouble(spot -> spot.label().rank()).toArray());
    }

    private static List<Integer> labels(List<StoredInterview> spots) {
        return spots.stream().map(spot -> spot.label().rank()).toList();
    }
}
