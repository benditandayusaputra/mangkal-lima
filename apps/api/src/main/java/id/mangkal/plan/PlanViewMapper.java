package id.mangkal.plan;

import id.mangkal.common.Jakarta;
import id.mangkal.plan.PlanViewRepository.StopReport;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

final class PlanViewMapper {

    private static final String MAPS_URL = "https://www.google.com/maps/dir/?api=1&destination=";

    private PlanViewMapper() {}

    static PlanView toView(PlanRow plan, List<StopRow> stops, Map<UUID, StopReport> reports, boolean hasAudio) {
        List<PlanStopView> main = stops.stream()
                .filter(stop -> stop.route() == StopRoute.MAIN)
                .map(stop -> toStop(stop, reports.get(stop.id())))
                .toList();
        BackupStopView backup = stops.stream()
                .filter(stop -> stop.route() == StopRoute.BACKUP)
                .findFirst()
                .map(stop -> new BackupStopView(
                        stop.label(), stop.location().lat(), stop.location().lng()))
                .orElse(null);
        return new PlanView(
                plan.id(), plan.date(), plan.version(), plan.status(), plan.changeReason(), hasAudio, main, backup);
    }

    private static PlanStopView toStop(StopRow stop, @Nullable StopReport report) {
        Optional<StopReport> reported = Optional.ofNullable(report);
        StopName name = StopName.of(stop.label());
        return new PlanStopView(
                stop.id(),
                stop.seq(),
                stop.route(),
                stop.label(),
                name.place(),
                name.whereabouts(),
                stop.location().lat(),
                stop.location().lng(),
                Jakarta.clockTime(stop.startsAt()),
                Jakarta.clockTime(stop.endsAt()),
                stop.reasons(),
                stop.confidence(),
                stop.isTrial(),
                reported.map(StopReport::value).orElse(null),
                reported.map(StopReport::reportId).orElse(null),
                MAPS_URL + stop.location().lat() + "," + stop.location().lng());
    }
}
