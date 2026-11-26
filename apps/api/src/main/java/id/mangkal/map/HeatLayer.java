package id.mangkal.map;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class HeatLayer {

    private final String modelVersion;
    private final List<HeatCell> cells;
    private final Map<Long, Integer> scoreByCell;
    private final Map<Long, CellScore> baseScores;
    private final Map<Long, CellQuality> qualities;

    HeatLayer(HeatKey key, List<Long> cellIds, int[] scores, LayerInputs inputs) {
        this.modelVersion = key.modelVersion();
        this.baseScores = inputs.baseScores();
        this.qualities = inputs.qualities();
        Map<Long, Integer> byCell = new HashMap<>();
        for (int index = 0; index < cellIds.size(); index++) {
            byCell.put(cellIds.get(index), scores[index]);
        }
        this.scoreByCell = Map.copyOf(byCell);
        this.cells = List.copyOf(inputs.cells());
    }

    public String modelVersion() {
        return modelVersion;
    }

    public List<HeatCell> cells() {
        return cells;
    }

    public Optional<Integer> scoreOf(long cell) {
        return Optional.ofNullable(scoreByCell.get(cell));
    }

    CellScore baseOf(long cell) {
        return baseScores.getOrDefault(cell, CellScore.empty(cell));
    }

    CellQuality qualityOf(long cell) {
        return qualities.getOrDefault(cell, CellQuality.NONE);
    }

    record LayerInputs(List<HeatCell> cells, Map<Long, CellScore> baseScores, Map<Long, CellQuality> qualities) {

        LayerInputs {
            cells = List.copyOf(cells);
            baseScores = Map.copyOf(baseScores);
            qualities = Map.copyOf(qualities);
        }
    }
}
