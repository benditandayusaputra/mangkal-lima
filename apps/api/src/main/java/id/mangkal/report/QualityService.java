package id.mangkal.report;

import id.mangkal.common.Jakarta;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class QualityService {

    private static final Duration COMPETITION_WINDOW = Duration.ofDays(28);

    private final QualityRepository qualities;
    private final VisitRepository visits;
    private final Clock clock;

    QualityService(QualityRepository qualities, VisitRepository visits, Clock clock) {
        this.qualities = qualities;
        this.visits = visits;
        this.clock = clock;
    }

    @Transactional
    public int recomputeAll() {
        OffsetDateTime now = Jakarta.now(clock);
        List<QualityKey> keys = qualities.reportedKeys();
        keys.forEach(key -> qualities.recompute(key, now));
        Map<CompetitionKey, Long> competition = qualities.competitionReports(now.minus(COMPETITION_WINDOW)).stream()
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        qualities.replaceCompetitionFeedback(competition, now);
        return keys.size();
    }

    @Transactional
    public int closeDay(LocalDate date) {
        return visits.closeDay(date);
    }
}
