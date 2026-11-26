package id.mangkal.vendor;

import id.mangkal.auth.MangkalUser;
import id.mangkal.auth.SessionSignIn;
import id.mangkal.common.ApiException;
import id.mangkal.plan.AudioLinkView;
import id.mangkal.plan.PlanQueryService;
import id.mangkal.plan.PlanService;
import id.mangkal.plan.PlanView;
import id.mangkal.report.DayOutcomeRequest;
import id.mangkal.report.HistoryService;
import id.mangkal.report.HistoryView;
import id.mangkal.report.ReportReasonRequest;
import id.mangkal.report.ReportRequest;
import id.mangkal.report.ReportService;
import id.mangkal.report.ReportSource;
import id.mangkal.report.ReportView;
import id.mangkal.report.VisitRequest;
import id.mangkal.report.VisitView;
import id.mangkal.voice.AudioService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.time.LocalDate;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/me")
class MeController {

    private final PlanService planService;
    private final PlanQueryService planQueries;
    private final ReportService reports;
    private final HistoryService history;
    private final VendorService vendors;
    private final AudioService audio;
    private final SessionSignIn sessions;

    MeController(
            PlanService planService,
            PlanQueryService planQueries,
            ReportService reports,
            HistoryService history,
            VendorService vendors,
            AudioService audio,
            SessionSignIn sessions) {
        this.planService = planService;
        this.planQueries = planQueries;
        this.reports = reports;
        this.history = history;
        this.vendors = vendors;
        this.audio = audio;
        this.sessions = sessions;
    }

    @GetMapping("/plan")
    PlanView plan(@AuthenticationPrincipal MangkalUser user, @RequestParam(required = false) @Nullable LocalDate date) {
        UUID vendorId = VendorPrincipal.vendorIdOf(user);
        return planQueries.require(vendorId, date == null ? planService.currentDate(vendorId) : date);
    }

    @GetMapping("/plan/audio")
    AudioLinkView planAudio(@AuthenticationPrincipal MangkalUser user) {
        UUID vendorId = VendorPrincipal.vendorIdOf(user);
        return planQueries
                .activePlanId(vendorId, planService.currentDate(vendorId))
                .flatMap(audio::linkFor)
                .orElseThrow(ApiException::notFound);
    }

    @PostMapping("/reports")
    @ResponseStatus(HttpStatus.CREATED)
    ReportView createReport(@AuthenticationPrincipal MangkalUser user, @Valid @RequestBody ReportRequest request) {
        return reports.submit(
                VendorPrincipal.vendorIdOf(user), request.planStopId(), request.value(), ReportSource.WEB);
    }

    @PatchMapping("/reports/{id}")
    ReportView addReportReason(
            @AuthenticationPrincipal MangkalUser user,
            @PathVariable UUID id,
            @Valid @RequestBody ReportReasonRequest request) {
        return reports.addReason(VendorPrincipal.vendorIdOf(user), id, request.reason(), request.note());
    }

    @PostMapping("/day-off")
    PlanView dayOff(@AuthenticationPrincipal MangkalUser user) {
        return planService.dayOff(VendorPrincipal.vendorIdOf(user)).plan();
    }

    @PostMapping("/sold-out")
    PlanView soldOut(@AuthenticationPrincipal MangkalUser user) {
        return planService.soldOut(VendorPrincipal.vendorIdOf(user)).plan();
    }

    @GetMapping("/settings")
    VendorSettings settings(@AuthenticationPrincipal MangkalUser user) {
        return vendors.settings(VendorPrincipal.vendorIdOf(user));
    }

    @PatchMapping("/settings")
    VendorSettings updateSettings(
            @AuthenticationPrincipal MangkalUser user, @Valid @RequestBody VendorSettingsUpdate request) {
        return vendors.updateSettings(VendorPrincipal.vendorIdOf(user), request);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    void revokeConsent(@AuthenticationPrincipal MangkalUser user, HttpServletRequest http) {
        vendors.revokeConsent(VendorPrincipal.vendorIdOf(user), user.id());
        sessions.signOut(http);
    }

    @GetMapping("/history")
    HistoryView history(
            @AuthenticationPrincipal MangkalUser user, @RequestParam(defaultValue = "14") @Min(1) @Max(14) int days) {
        return history.history(VendorPrincipal.vendorIdOf(user), days);
    }

    @PostMapping("/visits")
    @ResponseStatus(HttpStatus.CREATED)
    VisitView recordVisit(@AuthenticationPrincipal MangkalUser user, @Valid @RequestBody VisitRequest request) {
        return history.recordVisitHere(VendorPrincipal.vendorIdOf(user), request.location());
    }

    @PutMapping("/days/{date}/outcome")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void recordDayOutcome(
            @AuthenticationPrincipal MangkalUser user,
            @PathVariable LocalDate date,
            @Valid @RequestBody DayOutcomeRequest request) {
        history.recordDayOutcome(VendorPrincipal.vendorIdOf(user), date, request.outcome(), ReportSource.WEB);
    }
}
