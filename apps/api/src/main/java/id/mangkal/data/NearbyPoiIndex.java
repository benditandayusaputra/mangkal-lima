package id.mangkal.data;

import id.mangkal.data.BaseScoreRepository.CellCenter;
import id.mangkal.geo.Distances;
import id.mangkal.geo.H3Grid;
import id.mangkal.scoring.NearbyPoi;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
class NearbyPoiIndex {

    private static final int SEARCH_RINGS = 3;

    private final H3Grid grid;

    NearbyPoiIndex(H3Grid grid) {
        this.grid = grid;
    }

    List<ScoredCell> attach(List<CellCenter> cells, List<PoiPoint> pois) {
        Map<Long, List<PoiPoint>> byCell = pois.stream().collect(Collectors.groupingBy(PoiPoint::cell));
        return cells.stream()
                .map(cell -> new ScoredCell(cell.cell(), cell.center(), nearby(cell, byCell)))
                .toList();
    }

    private List<NearbyPoi> nearby(CellCenter cell, Map<Long, List<PoiPoint>> byCell) {
        return grid.disk(cell.cell(), SEARCH_RINGS).stream()
                .flatMap(other -> byCell.getOrDefault(other, List.of()).stream())
                .map(poi -> new NearbyPoi(
                        poi.category(), Distances.meters(cell.center(), poi.location()), poi.competesWith()))
                .toList();
    }
}
