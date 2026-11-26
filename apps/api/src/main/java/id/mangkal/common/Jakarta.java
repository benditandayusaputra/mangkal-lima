package id.mangkal.common;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public final class Jakarta {

    public static final ZoneId ZONE = ZoneId.of("Asia/Jakarta");
    private static final DateTimeFormatter CLOCK_TIME = DateTimeFormatter.ofPattern("HH:mm");

    private Jakarta() {}

    public static LocalDate today(Clock clock) {
        return LocalDate.now(clock.withZone(ZONE));
    }

    public static OffsetDateTime now(Clock clock) {
        return OffsetDateTime.now(clock.withZone(ZONE));
    }

    public static OffsetDateTime at(LocalDate date, LocalTime time) {
        return date.atTime(time).atZone(ZONE).toOffsetDateTime();
    }

    public static OffsetDateTime local(OffsetDateTime instant) {
        return instant.atZoneSameInstant(ZONE).toOffsetDateTime();
    }

    public static String clockTime(OffsetDateTime instant) {
        return local(instant).format(CLOCK_TIME);
    }

    public static LocalTime parseClockTime(String value) {
        return LocalTime.parse(value, CLOCK_TIME);
    }

    public static String clockTime(LocalTime time) {
        return time.format(CLOCK_TIME);
    }
}
