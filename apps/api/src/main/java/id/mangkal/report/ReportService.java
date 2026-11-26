package id.mangkal.report;

import id.mangkal.common.ApiException;
import id.mangkal.common.ErrorCode;
import id.mangkal.common.Ids;
import id.mangkal.common.Jakarta;
import id.mangkal.data.ActiveModel;
import id.mangkal.report.ReportRepository.CellStats;
import id.mangkal.scoring.DayType;
import id.mangkal.scoring.DayTypes;
import id.mangkal.scoring.ReportWeighting;
import java.time.Clock;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReportService {

    private static final Duration WEIGHT_WINDOW = Duration.ofDays(7);
    private static final Duration REASON_WINDOW = Duration.ofHours(24);

    private final ReportRepository reports;
    private final VisitRepository visits;
    private final QualityRepository qualities;
    private final ActiveModel model;
    private final Clock clock;

    ReportService(
            ReportRepository reports,
            VisitRepository visits,
            QualityRepository qualities,
            ActiveModel model,
            Clock clock) {
        this.reports = reports;
        this.visits = visits;
        this.qualities = qualities;
        this.model = model;
        this.clock = clock;
    }

    @Transactional
    public ReportView submit(UUID vendorId, UUID stopId, ReportValue value, ReportSource source) {
        ReportStop stop = reports.stopOf(stopId)
                .filter(found -> found.vendorId().equals(vendorId))
                .orElseThrow(ApiException::notFound);
        OffsetDateTime now = Jakarta.now(clock);
        if (stop.startsAt().isAfter(now)) {
            throw ApiException.conflict();
        }
        return reports.existingFor(stop).map(StoredReport::toView).orElseGet(() -> create(stop, value, source, now));
    }

    @Transactional
    public ReportView addReason(UUID vendorId, UUID reportId, ReportReason reason, @Nullable String note) {
        StoredReport report = reports.byId(reportId, vendorId).orElseThrow(ApiException::notFound);
        OffsetDateTime now = Jakarta.now(clock);
        if (report.reason() != null) {
            return report.toView();
        }
        if (report.createdAt().plus(REASON_WINDOW).isBefore(now)) {
            throw new ApiException(ErrorCode.REASON_WINDOW_CLOSED);
        }
        reports.setReason(reportId, reason, note == null ? null : note.strip(), now);
        if (ReasonRules.meansNotVisited(reason)) {
            reports.stopOf(report.planStopId())
                    .ifPresent(stop -> visits.upsertPlanned(
                            stop, VisitStatus.TIDAK_DIDATANGI, VisitEvidence.ALASAN_TIDAK_SAMPAI, reportId));
        }
        qualities.recompute(QualityKey.of(report.cell(), report.product(), report.hour(), report.dayType()), now);
        return reports.byId(reportId, vendorId).orElseThrow().toView();
    }

    private ReportView create(ReportStop stop, ReportValue value, ReportSource source, OffsetDateTime now) {
        ReportWeighting weighting = model.reportWeighting();
        int hour = Jakarta.local(stop.startsAt()).getHour();
        double relative = weighting.relativeValue(value.score(), stop.vendorBaseline());
        CellStats stats = reports.cellStats(stop.cell(), stop.product());
        boolean isOutlier = weighting.isOutlier(relative, stats.median(), stats.reports());
        int recent = reports.recentInCell(stop.vendorId(), stop.cell(), now.minus(WEIGHT_WINDOW));
        StoredReport stored = new StoredReport(
                Ids.newId(),
                stop.vendorId(),
                stop.stopId(),
                stop.cell(),
                stop.product(),
                hour,
                dayTypeOf(stop),
                value,
                null,
                now);
        reports.insert(new NewReport(stored, relative, weighting.weight(recent, isOutlier), isOutlier, source));
        int previous = reports.countByVendor(stop.vendorId()) - 1;
        reports.updateBaseline(
                stop.vendorId(), weighting.updatedBaseline(stop.vendorBaseline(), previous, value.score()));
        visits.upsertPlanned(stop, VisitStatus.DIDATANGI, VisitEvidence.LAPORAN, stored.id());
        qualities.recompute(QualityKey.of(stop.cell(), stop.product(), hour, stored.dayType()), now);
        return stored.toView();
    }

    private DayType dayTypeOf(ReportStop stop) {
        return DayTypes.of(stop.date(), reports.isHoliday(stop.date()), false);
    }
}
