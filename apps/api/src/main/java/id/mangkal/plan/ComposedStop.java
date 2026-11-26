package id.mangkal.plan;

import id.mangkal.scoring.Confidence;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

record ComposedStop(
        UUID stopPointId,
        long cell,
        StopRoute route,
        OffsetDateTime startsAt,
        OffsetDateTime endsAt,
        int score,
        Map<String, Double> components,
        List<String> reasons,
        Confidence confidence,
        boolean isTrial) {

    ComposedStop {
        components = Map.copyOf(components);
        reasons = List.copyOf(reasons);
    }
}
