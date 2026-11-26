package id.mangkal.admin;

import id.mangkal.common.AuditLog;
import id.mangkal.common.AuditLog.AuditEntry;
import id.mangkal.common.PageView;
import id.mangkal.geo.GeoPoint;
import id.mangkal.report.ModerationService;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class AdminModerationService {

    private final ModerationService moderation;
    private final AuditLog audit;

    AdminModerationService(ModerationService moderation, AuditLog audit) {
        this.moderation = moderation;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    PageView<ModerationItem> list(int limit, int offset) {
        return new PageView<>(
                moderation.flagged(limit, offset).stream()
                        .map(report -> new ModerationItem(
                                report.id(),
                                ModerationKind.FLAGGED_REPORT,
                                report.summary(),
                                new GeoPoint(report.lat(), report.lng()),
                                report.createdAt()))
                        .toList(),
                moderation.countFlagged());
    }

    @Transactional
    void approve(UUID actorId, UUID reportId) {
        moderation.approve(reportId);
        audit.record(AuditEntry.of(actorId, "REPORT_APPROVED", "reports", reportId));
    }

    @Transactional
    void reject(UUID actorId, UUID reportId) {
        moderation.reject(reportId);
        audit.record(AuditEntry.of(actorId, "REPORT_REJECTED", "reports", reportId));
    }
}
