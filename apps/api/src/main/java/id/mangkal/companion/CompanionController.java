package id.mangkal.companion;

import id.mangkal.common.ApiException;
import id.mangkal.common.PageQuery;
import id.mangkal.common.PageView;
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

    @GetMapping
    PageView<VendorSummary> listVendors(@Valid @ParameterObject PageQuery page) {
        throw ApiException.notImplemented();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    VendorDetail registerVendor(@Valid @RequestBody VendorRegistrationRequest request) {
        throw ApiException.notImplemented();
    }

    @GetMapping("/{id}")
    VendorDetail vendor(@PathVariable UUID id) {
        throw ApiException.notImplemented();
    }

    @PatchMapping("/{id}")
    VendorDetail updateVendor(@PathVariable UUID id, @Valid @RequestBody VendorUpdateRequest request) {
        throw ApiException.notImplemented();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    void deleteVendor(@PathVariable UUID id) {
        throw ApiException.notImplemented();
    }

    @GetMapping("/{id}/plan")
    PlanView vendorPlan(@PathVariable UUID id, @RequestParam(required = false) @Nullable LocalDate date) {
        throw ApiException.notImplemented();
    }

    @PostMapping("/{id}/login-link")
    @ResponseStatus(HttpStatus.CREATED)
    LoginLinkView createLoginLink(@PathVariable UUID id) {
        throw ApiException.notImplemented();
    }

    @GetMapping("/{id}/history")
    HistoryView vendorHistory(@PathVariable UUID id, @RequestParam(defaultValue = "30") @Min(1) @Max(30) int days) {
        throw ApiException.notImplemented();
    }

    @DeleteMapping("/{id}/passkeys")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void revokeVendorPasskeys(@PathVariable UUID id) {
        throw ApiException.notImplemented();
    }
}
