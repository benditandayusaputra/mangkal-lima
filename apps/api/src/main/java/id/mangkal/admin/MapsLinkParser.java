package id.mangkal.admin;

import id.mangkal.geo.GeoPoint;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class MapsLinkParser {

    static final Set<String> SHORT_HOSTS = Set.of("maps.app.goo.gl", "goo.gl");
    static final Set<String> MAP_HOSTS = Set.of("www.google.com", "google.com", "maps.google.com");

    private static final String NUMBER = "(-?\\d{1,3}(?:\\.\\d+)?)";
    private static final List<Pattern> PATTERNS = List.of(
            Pattern.compile("!3d" + NUMBER + "!4d" + NUMBER),
            Pattern.compile("@" + NUMBER + "," + NUMBER),
            Pattern.compile("/(?:search|place)/" + NUMBER + ",\\s*\\+?" + NUMBER),
            Pattern.compile("[?&](?:q|query|ll|destination|center)=" + NUMBER + ",\\s*" + NUMBER),
            Pattern.compile("^\\s*" + NUMBER + "\\s*,\\s*" + NUMBER + "\\s*$"));
    private static final double MAX_LAT = 90;
    private static final double MAX_LNG = 180;

    private MapsLinkParser() {}

    static Optional<GeoPoint> point(String text) {
        String decoded = URLDecoder.decode(text, StandardCharsets.UTF_8);
        for (Pattern pattern : PATTERNS) {
            Matcher match = pattern.matcher(decoded);
            if (match.find()) {
                double lat = Double.parseDouble(match.group(1));
                double lng = Double.parseDouble(match.group(2));
                if (Math.abs(lat) <= MAX_LAT && Math.abs(lng) <= MAX_LNG) return Optional.of(new GeoPoint(lat, lng));
            }
        }
        return Optional.empty();
    }

    static boolean isShort(URI uri) {
        return "https".equals(uri.getScheme()) && SHORT_HOSTS.contains(host(uri));
    }

    static boolean isMap(URI uri) {
        return "https".equals(uri.getScheme()) && (MAP_HOSTS.contains(host(uri)) || isShort(uri));
    }

    private static String host(URI uri) {
        return String.valueOf(uri.getHost()).toLowerCase(Locale.ROOT);
    }
}
