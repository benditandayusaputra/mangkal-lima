package id.mangkal.admin;

import id.mangkal.common.ApiException;
import id.mangkal.common.AuditLog;
import id.mangkal.common.AuditLog.AuditEntry;
import id.mangkal.common.ErrorCode;
import id.mangkal.common.Ids;
import id.mangkal.common.PageView;
import id.mangkal.geo.GeoPoint;
import id.mangkal.geo.H3Grid;
import id.mangkal.geo.StopPointKind;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class AdminStopPointService {

    private final StopPointRepository stops;
    private final H3Grid grid;
    private final AuditLog audit;

    AdminStopPointService(StopPointRepository stops, H3Grid grid, AuditLog audit) {
        this.stops = stops;
        this.grid = grid;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    PageView<StopPointView> list(int limit, int offset) {
        return new PageView<>(stops.page(limit, offset), stops.count());
    }

    @Transactional
    StopPointView save(UUID actorId, UUID id, StopPointRequest request) {
        stops.upsertStop(id, request, cellFor(request.location()));
        audit.record(AuditEntry.of(actorId, "STOP_POINT_SAVED", "stop_points", id));
        return stops.find(id).orElseThrow();
    }

    @Transactional
    StopPointView create(UUID actorId, StopPointRequest request) {
        return save(actorId, Ids.newId(), request);
    }

    @Transactional
    StopPointView update(UUID actorId, UUID id, StopPointRequest request) {
        if (stops.find(id).isEmpty()) {
            throw ApiException.notFound();
        }
        return save(actorId, id, request);
    }

    @Transactional
    void deactivate(UUID actorId, UUID id) {
        if (stops.deactivate(id) == 0) {
            throw ApiException.notFound();
        }
        audit.record(AuditEntry.of(actorId, "STOP_POINT_DEACTIVATED", "stop_points", id));
    }

    @Transactional(readOnly = true)
    PageView<PartnerView> partners(int limit, int offset) {
        return new PageView<>(stops.partners(limit, offset), stops.countPartners());
    }

    @Transactional
    PartnerView savePartner(UUID actorId, UUID id, PartnerRequest request) {
        StopPointRequest stop = new StopPointRequest(
                StopPointKind.TITIK_MITRA,
                request.label(),
                request.location(),
                request.sheltered(),
                request.capacity(),
                request.active());
        stops.upsertStop(id, stop, cellFor(request.location()));
        stops.upsertPartner(id, request);
        audit.record(AuditEntry.of(actorId, "PARTNER_SAVED", "partner_spots", id));
        return stops.findPartner(id).orElseThrow();
    }

    @Transactional
    PartnerView updatePartner(UUID actorId, UUID id, PartnerRequest request) {
        if (stops.findPartner(id).isEmpty()) {
            throw ApiException.notFound();
        }
        return savePartner(actorId, id, request);
    }

    @Transactional
    void deletePartner(UUID actorId, UUID id) {
        if (stops.deletePartner(id) == 0) {
            throw ApiException.notFound();
        }
        stops.deactivate(id);
        audit.record(AuditEntry.of(actorId, "PARTNER_DELETED", "partner_spots", id));
    }

    private long cellFor(GeoPoint location) {
        long cell = grid.cellOf(location);
        if (!stops.cellExists(cell)) {
            throw new ApiException(ErrorCode.OUTSIDE_SERVICE_AREA);
        }
        return cell;
    }
}
