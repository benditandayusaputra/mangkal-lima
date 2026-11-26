package id.mangkal.conversation;

import java.util.Locale;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

@Component
public class ChatTexts {

    private static final Locale INDONESIAN = Locale.forLanguageTag("id");

    private final MessageSource messages;

    ChatTexts(MessageSource messages) {
        this.messages = messages;
    }

    public String text(String key, Object... arguments) {
        return messages.getMessage(key, arguments, INDONESIAN);
    }

    ChatButton button(String id, String labelKey) {
        return new ChatButton(id, text(labelKey));
    }
}
