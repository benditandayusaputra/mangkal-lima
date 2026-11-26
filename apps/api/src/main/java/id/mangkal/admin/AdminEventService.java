package id.mangkal.admin;

import id.mangkal.common.ApiException;
import id.mangkal.common.AuditLog;
import id.mangkal.common.AuditLog.AuditEntry;
import id.mangkal.common.Ids;
import id.mangkal.common.PageView;
import id.mangkal.plan.ReplanQueue;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class AdminEventService {

    private final EventRepository events;
    private final ReplanQueue replans;
    private final AuditLog audit;

    AdminEventService(EventRepository events, ReplanQueue replans, AuditLog audit) {
        this.events = events;
        this.replans = replans;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    PageView<EventView> list(int limit, int offset) {
        return new PageView<>(events.page(limit, offset), events.count());
    }

    @Transactional
    EventView create(UUID actorId, EventRequest request) {
        return save(actorId, Ids.newId(), request, "EVENT_CREATED");
    }

    @Transactional
    EventView update(UUID actorId, UUID id, EventRequest request) {
        if (events.find(id).isEmpty()) {
            throw ApiException.notFound();
        }
        return save(actorId, id, request, "EVENT_UPDATED");
    }

    @Transactional
    void delete(UUID actorId, UUID id) {
        if (events.delete(id) == 0) {
            throw ApiException.notFound();
        }
        audit.record(AuditEntry.of(actorId, "EVENT_DELETED", "events", id));
    }

    private EventView save(UUID actorId, UUID id, EventRequest request, String action) {
        if (!request.endsAt().isAfter(request.startsAt())) {
            throw ApiException.invalid("endsAt", "Waktu selesai harus setelah waktu mulai");
        }
        events.upsert(id, request, actorId);
        audit.record(AuditEntry.of(actorId, action, "events", id));
        replans.queueNear(request.center(), request.radiusM(), request.endsAt());
        return events.find(id).orElseThrow();
    }
}
