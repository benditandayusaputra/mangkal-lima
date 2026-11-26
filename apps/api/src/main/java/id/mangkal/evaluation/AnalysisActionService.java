package id.mangkal.evaluation;

import id.mangkal.common.ApiException;
import id.mangkal.common.AuditLog;
import id.mangkal.common.AuditLog.AuditEntry;
import id.mangkal.common.Ids;
import id.mangkal.common.Jakarta;
import id.mangkal.common.PageView;
import java.time.Clock;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AnalysisActionService {

    private final AnalysisActionRepository actions;
    private final AuditLog audit;
    private final Clock clock;

    AnalysisActionService(AnalysisActionRepository actions, AuditLog audit, Clock clock) {
        this.actions = actions;
        this.audit = audit;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public PageView<AnalysisActionView> list(int limit, int offset) {
        return new PageView<>(actions.page(limit, offset), actions.count());
    }

    @Transactional
    public AnalysisActionView create(UUID actorId, AnalysisActionRequest request) {
        if (!actions.stopExists(request.stopPointId())) {
            throw ApiException.notFound();
        }
        UUID id = Ids.newId();
        actions.insert(id, actorId, request, Jakarta.now(clock));
        audit.record(AuditEntry.of(actorId, "ANALYSIS_ACTION_CREATED", "analysis_actions", id));
        return actions.find(id).orElseThrow();
    }

    @Transactional
    public void revoke(UUID actorId, UUID id) {
        if (actions.revoke(id, Jakarta.now(clock)) == 0) {
            throw ApiException.notFound();
        }
        audit.record(AuditEntry.of(actorId, "ANALYSIS_ACTION_REVOKED", "analysis_actions", id));
    }
}
