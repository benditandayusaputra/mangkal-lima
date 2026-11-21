package id.mangkal.vendor;

import id.mangkal.common.ApiException;
import id.mangkal.plan.AudioLinkView;
import id.mangkal.plan.PlanView;
import id.mangkal.report.DayOutcomeRequest;
import id.mangkal.report.FlagRequest;
import id.mangkal.report.HistoryView;
import id.mangkal.report.ReportReasonRequest;
import id.mangkal.report.ReportRequest;
import id.mangkal.report.ReportView;
import id.mangkal.report.VisitRequest;
import id.mangkal.report.VisitView;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.time.LocalDate;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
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

    @GetMapping("/plan")
    PlanView plan(@RequestParam(required = false) @Nullable LocalDate date) {
        throw ApiException.notImplemented();
    }

    @GetMapping("/plan/audio")
    AudioLinkView planAudio() {
        throw ApiException.notImplemented();
    }

    @PostMapping("/reports")
    @ResponseStatus(HttpStatus.CREATED)
    ReportView createReport(@Valid @RequestBody ReportRequest request) {
        throw ApiException.notImplemented();
    }

    @PatchMapping("/reports/{id}")
    ReportView addReportReason(@PathVariable UUID id, @Valid @RequestBody ReportReasonRequest request) {
        throw ApiException.notImplemented();
    }

    @PostMapping("/day-off")
    PlanView dayOff() {
        throw ApiException.notImplemented();
    }

    @PostMapping("/sold-out")
    PlanView soldOut() {
        throw ApiException.notImplemented();
    }

    @GetMapping("/settings")
    VendorSettings settings() {
        throw ApiException.notImplemented();
    }

    @PatchMapping("/settings")
    VendorSettings updateSettings(@Valid @RequestBody VendorSettingsUpdate request) {
        throw ApiException.notImplemented();
    }

    @PostMapping("/flags")
    @ResponseStatus(HttpStatus.ACCEPTED)
    void flagSpot(@Valid @RequestBody FlagRequest request) {
        throw ApiException.notImplemented();
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    void revokeConsent() {
        throw ApiException.notImplemented();
    }

    @GetMapping("/history")
    HistoryView history(@RequestParam(defaultValue = "14") @Min(1) @Max(14) int days) {
        throw ApiException.notImplemented();
    }

    @PostMapping("/visits")
    @ResponseStatus(HttpStatus.CREATED)
    VisitView recordVisit(@Valid @RequestBody VisitRequest request) {
        throw ApiException.notImplemented();
    }

    @PutMapping("/days/{date}/outcome")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void recordDayOutcome(@PathVariable LocalDate date, @Valid @RequestBody DayOutcomeRequest request) {
        throw ApiException.notImplemented();
    }
}
