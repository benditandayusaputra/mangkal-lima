package id.mangkal.channel.whatsapp;

import id.mangkal.common.MangkalProperties;
import id.mangkal.conversation.ChannelKind;
import id.mangkal.conversation.ChatButton;
import id.mangkal.conversation.ChatTexts;
import id.mangkal.conversation.ConversationRef;
import id.mangkal.conversation.MessagingChannel;
import id.mangkal.conversation.NumberedChoices;
import id.mangkal.conversation.OutgoingMessage;
import id.mangkal.voice.AudioMedia;
import id.mangkal.voice.AudioService;
import java.util.List;
import java.util.Optional;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "mangkal.whatsapp.provider", havingValue = "waha")
class WahaChannel implements MessagingChannel {

    private static final String PERSONAL_CHAT = "@c.us";
    private static final String LOGIN_PATH = "/m/";
    private static final String NUMBERED_HINT = "chat.numberedHint";

    private final WahaProperties properties;
    private final WahaClient client;
    private final AudioService audio;
    private final ChatTexts texts;
    private final MangkalProperties app;

    WahaChannel(
            WahaProperties properties, WahaClient client, AudioService audio, ChatTexts texts, MangkalProperties app) {
        this.properties = properties;
        this.client = client;
        this.audio = audio;
        this.texts = texts;
        this.app = app;
    }

    @Override
    public ChannelKind kind() {
        return ChannelKind.WHATSAPP;
    }

    @Override
    public boolean isAvailable() {
        return properties.canSend();
    }

    @Override
    public Optional<String> deliver(ConversationRef conversation, OutgoingMessage message) {
        String chatId = conversation.externalId().replace("+", "") + PERSONAL_CHAT;
        return switch (message) {
            case OutgoingMessage.Text text -> client.sendText(chatId, text.text());
            case OutgoingMessage.Buttons buttons ->
                client.sendText(chatId, numbered(buttons.text(), buttons.buttons()));
            case OutgoingMessage.Audio voice -> client.sendVoice(chatId, voiceOf(voice));
            case OutgoingMessage.Location location -> client.sendLocation(chatId, location);
            case OutgoingMessage.LocationRequest request -> client.sendText(chatId, request.text());
            case OutgoingMessage.Template template -> sendTemplate(chatId, template);
        };
    }

    private Optional<String> sendTemplate(String chatId, OutgoingMessage.Template template) {
        OutgoingMessage.Location header = template.header();
        if (header != null) {
            client.sendLocation(chatId, header);
        }
        return client.sendText(chatId, numbered(withLoginLink(template), template.quickReplies()));
    }

    private String withLoginLink(OutgoingMessage.Template template) {
        String token = template.urlParameter();
        return token == null
                ? template.renderedText()
                : template.renderedText() + "\n" + app.appBaseUrl() + LOGIN_PATH + token;
    }

    private String numbered(String text, List<ChatButton> choices) {
        return NumberedChoices.render(text, choices, texts.text(NUMBERED_HINT));
    }

    private byte[] voiceOf(OutgoingMessage.Audio voice) {
        return audio.media(voice.planId())
                .map(AudioMedia::bytes)
                .orElseThrow(() -> new IllegalStateException("Audio for plan is no longer available"));
    }
}
