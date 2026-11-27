package id.mangkal.data;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BaseScoreService {

    private final BaseScoreRepository repository;

    BaseScoreService(BaseScoreRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    List<ScoredCell> loadCells(NearbyPoiIndex index) {
        return index.attach(repository.serviceCells(), repository.pois());
    }

    @Transactional
    void replace(String version, List<BaseScoreRow> rows) {
        repository.prepareLongStatement();
        repository.deleteScores(version);
        for (int from = 0; from < rows.size(); from += SeedWriter.BATCH_SIZE) {
            repository.insert(version, rows.subList(from, Math.min(rows.size(), from + SeedWriter.BATCH_SIZE)));
        }
        repository.deleteOtherVersions(version);
    }
}
