package id.mangkal.plan;

import java.util.Arrays;

final class ScoredCandidate {

    private final StopCandidate candidate;
    private final double[] slotValues;
    private final boolean isSupported;

    ScoredCandidate(StopCandidate candidate, double[] slotValues, boolean isSupported) {
        this.candidate = candidate;
        this.slotValues = slotValues.clone();
        this.isSupported = isSupported;
    }

    StopCandidate candidate() {
        return candidate;
    }

    double[] slotValues() {
        return slotValues.clone();
    }

    boolean isSupported() {
        return isSupported;
    }

    double best() {
        return Arrays.stream(slotValues).max().orElse(0);
    }
}
