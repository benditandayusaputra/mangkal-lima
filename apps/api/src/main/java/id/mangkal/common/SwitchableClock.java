package id.mangkal.common;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.function.Supplier;
import org.jspecify.annotations.Nullable;

public final class SwitchableClock extends Clock {

    private static final ThreadLocal<@Nullable Instant> OVERRIDE = new ThreadLocal<>();

    private final Clock system;

    SwitchableClock(Clock system) {
        this.system = system;
    }

    public static <T> T at(Instant instant, Supplier<T> work) {
        Instant previous = OVERRIDE.get();
        OVERRIDE.set(instant);
        try {
            return work.get();
        } finally {
            if (previous == null) {
                OVERRIDE.remove();
            } else {
                OVERRIDE.set(previous);
            }
        }
    }

    @Override
    public ZoneId getZone() {
        return system.getZone();
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return new SwitchableClock(system.withZone(zone));
    }

    @Override
    public Instant instant() {
        Instant override = OVERRIDE.get();
        return override == null ? system.instant() : override;
    }
}
