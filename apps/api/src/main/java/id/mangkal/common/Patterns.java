package id.mangkal.common;

public final class Patterns {

    public static final String CLOCK_TIME = "^([01]\\d|2[0-3]):[0-5]\\d$";
    public static final String PHONE_E164 = "^\\+[1-9]\\d{7,14}$";
    public static final String H3_CELL = "^[0-9a-f]{15}$";
    public static final String LOGIN_TOKEN = "^[A-Za-z0-9_-]{43}$";
    public static final String BBOX = "^-?\\d+(\\.\\d+)?(,-?\\d+(\\.\\d+)?){3}$";

    private Patterns() {}
}
