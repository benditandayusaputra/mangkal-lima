package id.mangkal.companion;

import id.mangkal.auth.PasskeyService;
import id.mangkal.common.ApiException;
import id.mangkal.common.Jakarta;
import id.mangkal.common.PageView;
import id.mangkal.plan.PlanQueryService;
import id.mangkal.plan.PlanService;
import id.mangkal.plan.PlanView;
import id.mangkal.report.HistoryService;
import id.mangkal.report.HistoryView;
import id.mangkal.vendor.LoginLinkIssuer;
import id.mangkal.vendor.LoginLinkView;
import id.mangkal.vendor.NewVendor;
import id.mangkal.vendor.VendorDetail;
import id.mangkal.vendor.VendorRegistrationRequest;
import id.mangkal.vendor.VendorService;
import id.mangkal.vendor.VendorSummary;
import id.mangkal.vendor.VendorUpdateRequest;
import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

@Service
class CompanionService {

    private final VendorService vendors;
    private final PlanService planService;
    private final PlanQueryService planQueries;
    private final HistoryService history;
    private final LoginLinkIssuer links;
    private final PasskeyService passkeys;
    private final Clock clock;

    CompanionService(
            VendorService vendors,
            PlanService planService,
            PlanQueryService planQueries,
            HistoryService history,
            LoginLinkIssuer links,
            PasskeyService passkeys,
            Clock clock) {
        this.vendors = vendors;
        this.planService = planService;
        this.planQueries = planQueries;
        this.history = history;
        this.links = links;
        this.passkeys = passkeys;
        this.clock = clock;
    }

    PageView<VendorSummary> list(UUID companionId, int limit, int offset) {
        return vendors.listForCompanion(companionId, limit, offset);
    }

    VendorDetail register(UUID companionId, VendorRegistrationRequest request) {
        VendorDetail vendor = vendors.register(companionId, NewVendor.of(request), false);
        planService.generateIfMissing(vendor.id(), Jakarta.today(clock));
        return vendor;
    }

    VendorDetail detail(UUID companionId, UUID vendorId) {
        vendors.requireCompanionOf(companionId, vendorId);
        return vendors.detail(vendorId);
    }

    VendorDetail update(UUID companionId, UUID vendorId, VendorUpdateRequest request) {
        vendors.requireCompanionOf(companionId, vendorId);
        return vendors.update(vendorId, request, companionId);
    }

    void delete(UUID companionId, UUID vendorId) {
        vendors.requireCompanionOf(companionId, vendorId);
        vendors.revokeConsent(vendorId, companionId);
    }

    PlanView plan(UUID companionId, UUID vendorId, @Nullable LocalDate date) {
        vendors.requireCompanionOf(companionId, vendorId);
        return planQueries.require(vendorId, date == null ? planService.currentDate(vendorId) : date);
    }

    PlanView preview(UUID companionId, UUID vendorId) {
        vendors.requireCompanionOf(companionId, vendorId);
        LocalDate tomorrow = planService.currentDate(vendorId).plusDays(1);
        return planService.preview(vendorId, tomorrow).orElseThrow(ApiException::notFound);
    }

    LoginLinkView loginLink(UUID companionId, UUID vendorId) {
        vendors.requireCompanionOf(companionId, vendorId);
        return links.issue(vendorId);
    }

    HistoryView history(UUID companionId, UUID vendorId, int days) {
        vendors.requireCompanionOf(companionId, vendorId);
        return history.history(vendorId, days);
    }

    void revokePasskeys(UUID companionId, UUID vendorId) {
        vendors.requireCompanionOf(companionId, vendorId);
        passkeys.revokeAll(companionId, vendors.userIdOf(vendorId));
    }
}
