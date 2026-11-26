package id.mangkal.evaluation;

import id.mangkal.common.ApiException;
import id.mangkal.common.Ids;
import id.mangkal.common.Jakarta;
import id.mangkal.common.PageView;
import id.mangkal.data.ModelVersionRegistry;
import java.time.Clock;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AnalysisService {

    private static final Duration IGNORE_WINDOW = Duration.ofDays(28);

    private final AnalysisRepository analysis;
    private final AnalysisSnapshots snapshots;
    private final ModelVersionRegistry versions;
    private final Clock clock;

    AnalysisService(
            AnalysisRepository analysis, AnalysisSnapshots snapshots, ModelVersionRegistry versions, Clock clock) {
        this.analysis = analysis;
        this.snapshots = snapshots;
        this.versions = versions;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public AnalysisView analyze(AnalysisQuery query) {
        if (query.to().isBefore(query.from())) {
            throw ApiException.invalid("to", "Tanggal akhir harus setelah tanggal awal");
        }
        AnalysisFilter filter = AnalysisFilter.of(query);
        return new AnalysisView(
                query.from(),
                query.to(),
                versions.scoredVersion(),
                summary(filter),
                analysis.calibration(filter),
                analysis.missedStops(filter, Jakarta.now(clock).minus(IGNORE_WINDOW)),
                analysis.reasons(filter));
    }

    @Transactional
    public AnalysisReportView snapshot(AnalysisRunRequest request) {
        AnalysisView view = analyze(new AnalysisQuery(request.from(), request.to(), null, null));
        return snapshots.save(Ids.newId(), view, Jakarta.now(clock));
    }

    @Transactional(readOnly = true)
    public PageView<AnalysisReportView> reports(int limit, int offset) {
        return snapshots.page(limit, offset);
    }

    @Transactional(readOnly = true)
    public String csv(UUID reportId) {
        List<MissedStop> missed = snapshots.missedStops(reportId).orElseThrow(ApiException::notFound);
        StringBuilder csv = new StringBuilder("stop_point_id,label,score,counted_reports,sepi_share,top_reason\n");
        missed.forEach(stop -> csv.append(stop.stopPointId())
                .append(',')
                .append(quote(stop.label()))
                .append(',')
                .append(stop.score())
                .append(',')
                .append(stop.countedReports())
                .append(',')
                .append(stop.sepiShare())
                .append(',')
                .append(stop.topReason() == null ? "" : stop.topReason().name())
                .append('\n'));
        return csv.toString();
    }

    private AnalysisSummary summary(AnalysisFilter filter) {
        Double high = analysis.goodShare(filter, true).orElse(null);
        Double low = analysis.goodShare(filter, false).orElse(null);
        Double visitRate = analysis.visitRate(filter).orElse(null);
        return new AnalysisSummary(
                analysis.countedReports(filter),
                visitRate == null ? 0 : visitRate,
                high == null || low == null ? null : high - low,
                visitRate,
                analysis.moreSoldShare(filter).orElse(null));
    }

    private static String quote(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
