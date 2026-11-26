package id.mangkal.scoring;

import java.time.DayOfWeek;
import java.time.LocalDate;

public final class DayTypes {

    private DayTypes() {}

    public static DayType of(LocalDate date, boolean isHoliday, boolean isRamadan) {
        if (isHoliday) {
            return DayType.HOLIDAY;
        }
        DayOfWeek day = date.getDayOfWeek();
        if (day == DayOfWeek.SUNDAY) {
            return DayType.SUNDAY;
        }
        if (day == DayOfWeek.SATURDAY) {
            return DayType.SATURDAY;
        }
        return isRamadan ? DayType.RAMADAN : DayType.WEEKDAY;
    }
}
