package id.mangkal.common;

public final class PhoneMask {

    private static final int VISIBLE_PREFIX = 6;
    private static final int VISIBLE_SUFFIX = 3;
    private static final String MASK = "****";

    private PhoneMask() {}

    public static String mask(String phoneE164) {
        if (phoneE164.length() <= VISIBLE_PREFIX + VISIBLE_SUFFIX) {
            return MASK;
        }
        return phoneE164.substring(0, VISIBLE_PREFIX) + MASK + phoneE164.substring(phoneE164.length() - VISIBLE_SUFFIX);
    }
}
