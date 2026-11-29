package id.mangkal.conversation;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

public final class NumberedChoices {

    private static final int FIRST_NUMBER = 1;
    private static final Pattern NUMBER = Pattern.compile("\\d{1,2}");
    private static final Pattern TRAILING_PUNCTUATION = Pattern.compile("[.)]+$");

    private NumberedChoices() {}

    public static String render(String text, List<ChatButton> choices, String hint) {
        if (choices.isEmpty()) {
            return text;
        }
        StringBuilder rendered = new StringBuilder(text).append("\n\n");
        for (int index = 0; index < choices.size(); index++) {
            rendered.append(index + FIRST_NUMBER)
                    .append(". ")
                    .append(choices.get(index).title())
                    .append('\n');
        }
        return rendered.append('\n').append(hint).toString();
    }

    static Optional<String> resolve(String reply, List<ChatButton> choices) {
        String answer = TRAILING_PUNCTUATION.matcher(reply.strip()).replaceAll("");
        if (NUMBER.matcher(answer).matches()) {
            int index = Integer.parseInt(answer) - FIRST_NUMBER;
            return index >= 0 && index < choices.size()
                    ? Optional.of(choices.get(index).id())
                    : Optional.empty();
        }
        String title = answer.toLowerCase(Locale.ROOT);
        return choices.stream()
                .filter(choice -> choice.title().toLowerCase(Locale.ROOT).equals(title))
                .map(ChatButton::id)
                .findFirst();
    }
}
