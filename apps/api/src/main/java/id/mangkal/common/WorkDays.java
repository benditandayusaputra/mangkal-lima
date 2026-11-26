package id.mangkal.common;

import java.time.DayOfWeek;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

public final class WorkDays {

    private WorkDays() {}

    public static int toMask(Collection<DayOfWeek> days) {
        return days.stream().mapToInt(day -> 1 << (day.getValue() - 1)).reduce(0, (left, right) -> left | right);
    }

    public static List<DayOfWeek> fromMask(int mask) {
        return Arrays.stream(DayOfWeek.values())
                .filter(day -> includes(mask, day))
                .toList();
    }

    public static boolean includes(int mask, DayOfWeek day) {
        return (mask & (1 << (day.getValue() - 1))) != 0;
    }
}
