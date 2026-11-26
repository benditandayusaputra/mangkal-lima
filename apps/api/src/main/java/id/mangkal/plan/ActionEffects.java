package id.mangkal.plan;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

record ActionEffects(Set<UUID> lowered, Map<UUID, Integer> flaggedCompetitors) {

    static final ActionEffects NONE = new ActionEffects(Set.of(), Map.of());

    ActionEffects {
        lowered = Set.copyOf(lowered);
        flaggedCompetitors = Map.copyOf(flaggedCompetitors);
    }

    boolean isLowered(UUID stopPointId) {
        return lowered.contains(stopPointId);
    }

    boolean isFlagged(UUID stopPointId) {
        return flaggedCompetitors.containsKey(stopPointId);
    }
}
