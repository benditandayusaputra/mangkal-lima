package id.mangkal.scoring;

public enum HourBucket {
    PAGI,
    SIANG,
    SORE,
    MALAM;

    private static final int MORNING_FROM = 4;
    private static final int NOON_FROM = 11;
    private static final int AFTERNOON_FROM = 15;
    private static final int EVENING_FROM = 18;

    public static HourBucket of(int hour) {
        if (hour >= MORNING_FROM && hour < NOON_FROM) {
            return PAGI;
        }
        if (hour >= NOON_FROM && hour < AFTERNOON_FROM) {
            return SIANG;
        }
        if (hour >= AFTERNOON_FROM && hour < EVENING_FROM) {
            return SORE;
        }
        return MALAM;
    }
}
