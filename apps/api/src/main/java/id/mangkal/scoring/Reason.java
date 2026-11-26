package id.mangkal.scoring;

import org.jspecify.annotations.Nullable;

public record Reason(ReasonKind kind, int count, @Nullable PoiCategory category) {

    public static Reason of(ReasonKind kind) {
        return new Reason(kind, 0, null);
    }
}
