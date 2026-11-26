package id.mangkal.plan;

import id.mangkal.common.ApiException;
import id.mangkal.common.Jakarta;
import id.mangkal.geo.GeoPoint;
import id.mangkal.jobs.NewOutboxJob;
import id.mangkal.jobs.OutboxKeys;
import id.mangkal.jobs.OutboxKind;
import id.mangkal.jobs.OutboxQueue;
import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReplanQueue {

    private final ReplanTargets targets;
    private final OutboxQueue outbox;
    private final Clock clock;

    ReplanQueue(ReplanTargets targets, OutboxQueue outbox, Clock clock) {
        this.targets = targets;
        this.outbox = outbox;
        this.clock = clock;
    }

    @Transactional
    public ReplanResult queue(ReplanRequest request) {
        LocalDate today = Jakarta.today(clock);
        List<UUID> vendors = switch (request.scope()) {
            case VENDOR -> List.of(requireVendor(request));
            case AREA -> targets.inArea(today, requireArea(request));
            case ALL -> targets.all(today);
        };
        return new ReplanResult(enqueue(vendors, PlanChange.ADMIN));
    }

    @Transactional
    public int queueNear(GeoPoint center, int radiusMeters, OffsetDateTime until) {
        return enqueue(targets.near(Jakarta.today(clock), center, radiusMeters, until), PlanChange.EVENT);
    }

    @Transactional
    int queueVendors(List<UUID> vendors, PlanChange change) {
        return enqueue(vendors, change);
    }

    private int enqueue(List<UUID> vendors, PlanChange change) {
        OffsetDateTime now = Jakarta.now(clock);
        outbox.enqueueAll(vendors.stream()
                .map(vendor -> new NewOutboxJob(
                        OutboxKind.REPLAN,
                        Map.of(OutboxKeys.VENDOR, vendor.toString(), OutboxKeys.REASON, change.name()),
                        now,
                        null))
                .toList());
        return vendors.size();
    }

    private static UUID requireVendor(ReplanRequest request) {
        UUID vendor = request.vendorId();
        if (vendor == null) {
            throw ApiException.invalid("vendorId", "Pilih pedagang");
        }
        return vendor;
    }

    private static String requireArea(ReplanRequest request) {
        String area = request.area();
        if (area == null || area.isBlank()) {
            throw ApiException.invalid("area", "Isi nama wilayah");
        }
        return area.strip();
    }
}
