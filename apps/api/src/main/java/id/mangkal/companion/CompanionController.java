package id.mangkal.companion;

import id.mangkal.auth.MangkalUser;
import id.mangkal.common.PageQuery;
import id.mangkal.common.PageView;
import id.mangkal.common.Paging;
import id.mangkal.plan.PlanView;
import id.mangkal.report.HistoryView;
import id.mangkal.vendor.LoginLinkView;
import id.mangkal.vendor.VendorDetail;
import id.mangkal.vendor.VendorRegistrationRequest;
import id.mangkal.vendor.VendorSummary;
import id.mangkal.vendor.VendorUpdateRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.time.LocalDate;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/companion/vendors")
class CompanionController {

    private final CompanionService companion;

    CompanionController(CompanionService companion) {
        this.companion = companion;
    }

    @GetMapping
    PageView<VendorSummary> listVendors(
            @AuthenticationPrincipal MangkalUser user, @Valid @ParameterObject PageQuery page) {
        return companion.list(user.id(), Paging.size(page), Paging.offset(page));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    VendorDetail registerVendor(
            @AuthenticationPrincipal MangkalUser user, @Valid @RequestBody VendorRegistrationRequest request) {
        return companion.register(user.id(), request);
    }

    @GetMapping("/{id}")
    VendorDetail vendor(@AuthenticationPrincipal MangkalUser user, @PathVariable UUID id) {
        return companion.detail(user.id(), id);
    }

    @PatchMapping("/{id}")
    VendorDetail updateVendor(
            @AuthenticationPrincipal MangkalUser user,
            @PathVariable UUID id,
            @Valid @RequestBody VendorUpdateRequest request) {
        return companion.update(user.id(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    void deleteVendor(@AuthenticationPrincipal MangkalUser user, @PathVariable UUID id) {
        companion.delete(user.id(), id);
    }

    @GetMapping("/{id}/plan")
    PlanView vendorPlan(
            @AuthenticationPrincipal MangkalUser user,
            @PathVariable UUID id,
            @RequestParam(required = false) @Nullable LocalDate date) {
        return companion.plan(user.id(), id, date);
    }

    @GetMapping("/{id}/plan/preview")
    PlanView vendorPlanPreview(@AuthenticationPrincipal MangkalUser user, @PathVariable UUID id) {
        return companion.preview(user.id(), id);
    }

    @PostMapping("/{id}/login-link")
    @ResponseStatus(HttpStatus.CREATED)
    LoginLinkView createLoginLink(@AuthenticationPrincipal MangkalUser user, @PathVariable UUID id) {
        return companion.loginLink(user.id(), id);
    }

    @GetMapping("/{id}/history")
    HistoryView vendorHistory(
            @AuthenticationPrincipal MangkalUser user,
            @PathVariable UUID id,
            @RequestParam(defaultValue = "30") @Min(1) @Max(30) int days) {
        return companion.history(user.id(), id, days);
    }

    @DeleteMapping("/{id}/passkeys")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void revokeVendorPasskeys(@AuthenticationPrincipal MangkalUser user, @PathVariable UUID id) {
        companion.revokePasskeys(user.id(), id);
    }
}
