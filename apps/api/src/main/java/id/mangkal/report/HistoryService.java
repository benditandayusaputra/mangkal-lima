package id.mangkal.report;

import id.mangkal.common.ApiException;
import id.mangkal.common.Jakarta;
import id.mangkal.geo.GeoPoint;
import id.mangkal.geo.H3Grid;
import id.mangkal.report.HistoryRepository.DatedVisit;
import id.mangkal.scoring.ProductType;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HistoryService {

    private static final Locale INDONESIAN = Locale.forLanguageTag("id");

    private final HistoryRepository history;
    private final VisitRepository visits;
    private final H3Grid grid;
    private final MessageSource messages;
    private final Clock clock;

    HistoryService(
            HistoryRepository history, VisitRepository visits, H3Grid grid, MessageSource messages, Clock clock) {
        this.history = history;
        this.visits = visits;
        this.grid = grid;
        this.messages = messages;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public HistoryView history(UUID vendorId, int days) {
        LocalDate to = Jakarta.today(clock);
        LocalDate from = to.minusDays(days - 1L);
        String offScheduleLabel = messages.getMessage("visit.offSchedule", null, INDONESIAN);
        Map<LocalDate, List<HistoryVisit>> byDate = Stream.concat(
                        history.plannedVisits(vendorId, from, to).stream(),
                        history.offScheduleVisits(vendorId, from, to, offScheduleLabel).stream())
                .collect(Collectors.groupingBy(
                        DatedVisit::date, Collectors.mapping(DatedVisit::visit, Collectors.toList())));
        Map<LocalDate, DayOutcome> outcomes = history.outcomes(vendorId, from, to);
        List<HistoryDay> result = Stream.concat(byDate.keySet().stream(), outcomes.keySet().stream())
                .distinct()
                .sorted(Comparator.reverseOrder())
                .map(date -> new HistoryDay(date, outcomes.get(date), byDate.getOrDefault(date, List.of())))
                .toList();
        return new HistoryView(result);
    }

    @Transactional
    public VisitView recordVisitHere(UUID vendorId, GeoPoint location) {
        return recordVisitInCell(vendorId, grid.cellOf(location));
    }

    @Transactional
    public VisitView recordVisitInCell(UUID vendorId, long cell) {
        LocalDate today = Jakarta.today(clock);
        UUID id = visits.insertOffSchedule(vendorId, today, cell, productOf(vendorId));
        return new VisitView(id, today, VisitStatus.DI_LUAR_JADWAL);
    }

    @Transactional
    public void recordDayOutcome(UUID vendorId, LocalDate day, DayOutcome outcome, ReportSource source) {
        if (day.isAfter(Jakarta.today(clock))) {
            throw ApiException.invalid("date", "Tanggal belum terjadi");
        }
        history.saveOutcome(vendorId, day, outcome, source);
    }

    private ProductType productOf(UUID vendorId) {
        return history.productOf(vendorId).orElseThrow(ApiException::notFound);
    }
}
