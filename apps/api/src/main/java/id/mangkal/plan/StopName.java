package id.mangkal.plan;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

record StopName(String place, List<String> whereabouts) {

    private static final Pattern LEADING_POSITION = Pattern.compile(
            "^(?<position>depan|ujung|dekat|seberang|samping|belakang|pojok|sebelah|pinggir)\\s+(?<rest>.+)$",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern TRAILING_RELATION = Pattern.compile(
            "^(?<place>.+?)\\s+(?<relation>dekat|belakang|depan|samping|seberang|sebelah)\\s+(?<landmark>.+)$",
            Pattern.CASE_INSENSITIVE);

    StopName {
        whereabouts = List.copyOf(whereabouts);
    }

    static StopName of(String label) {
        String trimmed = label.strip();
        Matcher leading = LEADING_POSITION.matcher(trimmed);
        boolean hasLeading = leading.matches();
        String rest = hasLeading ? leading.group("rest") : trimmed;
        Matcher relation = TRAILING_RELATION.matcher(rest);
        boolean hasRelation = relation.matches();
        String place = hasRelation ? relation.group("place") : rest;
        List<String> whereabouts = new ArrayList<>();
        if (hasLeading) whereabouts.add(leading.group("position").toLowerCase(Locale.ROOT) + " " + place);
        if (hasRelation)
            whereabouts.add(relation.group("relation").toLowerCase(Locale.ROOT) + " " + relation.group("landmark"));
        return new StopName(capitalize(place), whereabouts);
    }

    private static String capitalize(String text) {
        return text.isEmpty() ? text : Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }
}
