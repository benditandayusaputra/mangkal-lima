package id.mangkal.scoring;

public enum DayClass {
    WEEKDAY,
    WEEKEND;

    public static DayClass of(DayType dayType) {
        return dayType == DayType.WEEKDAY || dayType == DayType.RAMADAN ? WEEKDAY : WEEKEND;
    }
}
