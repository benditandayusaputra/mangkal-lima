package id.mangkal.map;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import id.mangkal.data.ActiveModel;
import id.mangkal.data.ModelVersionRegistry;
import id.mangkal.geo.H3Grid;
import id.mangkal.scoring.DayType;
import id.mangkal.scoring.Percentiles;
import id.mangkal.scoring.ProductType;
import id.mangkal.scoring.ScoreFormula;
import id.mangkal.scoring.ScoreInputs;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HeatLayerService {

    private static final Duration CACHE_LIFETIME = Duration.ofMinutes(10);
    private static final int MAX_LAYERS = 720;

    private final HeatRepository repository;
    private final ModelVersionRegistry versions;
    private final ActiveModel model;
    private final H3Grid grid;
    private final Cache<HeatKey, HeatLayer> layers = Caffeine.newBuilder()
            .expireAfterWrite(CACHE_LIFETIME)
            .maximumSize(MAX_LAYERS)
            .build();

    HeatLayerService(HeatRepository repository, ModelVersionRegistry versions, ActiveModel model, H3Grid grid) {
        this.repository = repository;
        this.versions = versions;
        this.model = model;
        this.grid = grid;
    }

    @Transactional(readOnly = true)
    public HeatLayer layer(ProductType product, DayType dayType, int hour) {
        HeatKey key = new HeatKey(versions.scoredVersion(), product, dayType, hour);
        return layers.get(key, this::build);
    }

    public int percentile(ProductType product, DayType dayType, int hour, long cell) {
        return layer(product, dayType, hour).scoreOf(cell).orElse(0);
    }

    public void evictAll() {
        layers.invalidateAll();
    }

    private HeatLayer build(HeatKey key) {
        List<Long> cells = repository.serviceCells();
        Map<Long, CellScore> base = repository.baseScores(key);
        Map<Long, CellQuality> qualities = repository.qualities(key);
        Map<Long, String> names = repository.kelurahanNames();
        ScoreFormula formula = model.formula();
        double[] raw = cells.stream()
                .mapToDouble(cell -> rawScore(
                        formula,
                        base.getOrDefault(cell, CellScore.empty(cell)),
                        qualities.getOrDefault(cell, CellQuality.NONE)))
                .toArray();
        int[] scores = Percentiles.rank(raw);
        List<HeatCell> heat = IntStream.range(0, cells.size())
                .filter(index -> raw[index] > 0)
                .mapToObj(
                        index -> new HeatCell(grid.toHex(cells.get(index)), scores[index], names.get(cells.get(index))))
                .toList();
        return new HeatLayer(key, cells, scores, new HeatLayer.LayerInputs(heat, base, qualities));
    }

    static double rawScore(ScoreFormula formula, CellScore base, CellQuality quality) {
        double qualityHat = formula.qualityHat(quality.reports(), quality.meanRelative());
        return formula.score(new ScoreInputs(base.demand(), base.competitors(), 0, 1, 1, qualityHat));
    }
}
