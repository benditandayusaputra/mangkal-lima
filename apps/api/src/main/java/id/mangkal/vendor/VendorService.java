package id.mangkal.vendor;

import id.mangkal.auth.AccountService;
import id.mangkal.auth.PasskeyService;
import id.mangkal.common.ApiException;
import id.mangkal.common.AuditLog;
import id.mangkal.common.AuditLog.AuditEntry;
import id.mangkal.common.Ids;
import id.mangkal.common.Jakarta;
import id.mangkal.common.PageView;
import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VendorService {

    private static final String DATA_PROCESSING = "DATA_PROCESSING";
    private static final String WHATSAPP = "WHATSAPP";
    private static final String PILOT_STUDY = "PILOT_STUDY";

    private final VendorRepository vendors;
    private final VendorRules rules;
    private final VendorRemoval removal;
    private final AccountService accounts;
    private final PasskeyService passkeys;
    private final AuditLog audit;
    private final Clock clock;

    VendorService(
            VendorRepository vendors,
            VendorRules rules,
            VendorRemoval removal,
            AccountService accounts,
            PasskeyService passkeys,
            AuditLog audit,
            Clock clock) {
        this.vendors = vendors;
        this.rules = rules;
        this.removal = removal;
        this.accounts = accounts;
        this.passkeys = passkeys;
        this.audit = audit;
        this.clock = clock;
    }

    @Transactional
    public VendorDetail register(@Nullable UUID companionId, NewVendor spec, boolean isDemo) {
        long homeCell = isDemo ? rules.cellOf(spec.home()) : rules.requireServiceCell(spec.home());
        VendorRules.requireWorkWindow(Jakarta.parseClockTime(spec.workStart()), Jakarta.parseClockTime(spec.workEnd()));
        UUID userId = accounts.createVendorAccount(spec.nickname());
        VendorRecord vendor = spec.toRecord(Ids.newId(), userId);
        vendors.insert(vendor, homeCell, isDemo);
        OffsetDateTime now = Jakarta.now(clock);
        vendors.grantConsent(vendor.id(), DATA_PROCESSING, companionId, now);
        if (spec.consents().isWhatsapp() && spec.waPhone() != null) {
            vendors.grantConsent(vendor.id(), WHATSAPP, companionId, now);
        }
        if (spec.consents().isPilotStudy()) {
            vendors.grantConsent(vendor.id(), PILOT_STUDY, companionId, now);
        }
        if (companionId != null) {
            vendors.linkCompanion(companionId, vendor.id());
            audit.record(AuditEntry.of(companionId, "VENDOR_REGISTERED", "vendors", vendor.id()));
        }
        return VendorViews.detail(vendor, false, spec.consents().isWhatsapp() && spec.waPhone() != null);
    }

    @Transactional(readOnly = true)
    public VendorDetail detail(UUID vendorId) {
        VendorRecord vendor = require(vendorId);
        return VendorViews.detail(
                vendor,
                vendor.userId() != null && passkeys.hasPasskey(vendor.userId()),
                vendors.hasConsent(vendorId, WHATSAPP));
    }

    @Transactional(readOnly = true)
    public VendorSettings settings(UUID vendorId) {
        return VendorViews.settings(require(vendorId));
    }

    @Transactional
    public VendorDetail update(UUID vendorId, VendorUpdateRequest request, UUID actorId) {
        if (Boolean.TRUE.equals(request.removeWaPhone()) && request.waPhone() != null) {
            throw ApiException.invalid("removeWaPhone", "Pilih salah satu: ganti nomor atau hapus nomor");
        }
        apply(require(vendorId), VendorChanges.of(request));
        if (request.consentWhatsapp() != null) {
            changeWhatsappConsent(vendorId, request.consentWhatsapp(), actorId);
        }
        return detail(vendorId);
    }

    private void changeWhatsappConsent(UUID vendorId, boolean isGiven, UUID actorId) {
        if (isGiven == vendors.hasConsent(vendorId, WHATSAPP)) {
            return;
        }
        OffsetDateTime now = Jakarta.now(clock);
        if (isGiven) {
            vendors.grantConsent(vendorId, WHATSAPP, actorId, now);
        } else {
            vendors.revokeConsent(vendorId, WHATSAPP, now);
        }
        String action = isGiven ? "WHATSAPP_CONSENT_GRANTED" : "WHATSAPP_CONSENT_REVOKED";
        audit.record(AuditEntry.of(actorId, action, "vendors", vendorId));
    }

    @Transactional
    public VendorSettings updateSettings(UUID vendorId, VendorSettingsUpdate request) {
        apply(require(vendorId), VendorChanges.of(request));
        return settings(vendorId);
    }

    @Transactional(readOnly = true)
    public boolean canReceiveWhatsapp(UUID vendorId) {
        VendorRecord vendor = require(vendorId);
        return vendor.waPhone() != null && vendors.hasConsent(vendorId, WHATSAPP);
    }

    @Transactional(readOnly = true)
    public PageView<VendorSummary> listForCompanion(UUID companionId, int limit, int offset) {
        LocalDate today = Jakarta.today(clock);
        return new PageView<>(
                vendors.listForCompanion(companionId, today, limit, offset).stream()
                        .map(row -> new VendorSummary(
                                row.id(),
                                row.nickname(),
                                row.product(),
                                row.vehicle(),
                                row.todayStatus(),
                                row.userId() != null && passkeys.hasPasskey(row.userId())))
                        .toList(),
                vendors.countForCompanion(companionId));
    }

    @Transactional(readOnly = true)
    public void requireCompanionOf(UUID companionId, UUID vendorId) {
        if (vendors.findForCompanion(vendorId, companionId).isEmpty()) {
            throw ApiException.notFound();
        }
    }

    @Transactional(readOnly = true)
    public UUID userIdOf(UUID vendorId) {
        UUID userId = require(vendorId).userId();
        if (userId == null) {
            throw ApiException.notFound();
        }
        return userId;
    }

    @Transactional
    public void revokeConsent(UUID vendorId, UUID actorId) {
        VendorRecord vendor = require(vendorId);
        removal.remove(vendor.id());
        audit.record(AuditEntry.of(actorId, "CONSENT_REVOKED", "vendors", vendorId));
        if (vendor.userId() != null) {
            accounts.deleteVendorAccount(vendor.userId());
        }
    }

    @Transactional
    public void removeDemo(UUID vendorId) {
        vendors.find(vendorId).ifPresent(vendor -> {
            removal.remove(vendor.id());
            if (vendor.userId() != null) {
                accounts.deleteVendorAccount(vendor.userId());
            }
        });
    }

    private void apply(VendorRecord current, VendorChanges changes) {
        VendorRecord updated = current.with(changes);
        VendorRules.requireWorkWindow(updated.workStart(), updated.workEnd());
        long homeCell = rules.requireServiceCell(updated.home());
        vendors.update(updated, homeCell, Jakarta.now(clock));
        if (changes.nickname() != null && updated.userId() != null) {
            accounts.renameVendorAccount(updated.userId(), changes.nickname());
        }
    }

    private VendorRecord require(UUID vendorId) {
        return vendors.find(vendorId).orElseThrow(ApiException::notFound);
    }
}
