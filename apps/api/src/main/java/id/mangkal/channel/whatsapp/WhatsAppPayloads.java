package id.mangkal.channel.whatsapp;

import id.mangkal.conversation.ChatButton;
import id.mangkal.conversation.OutgoingMessage;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

final class WhatsAppPayloads {

    private static final int MAX_BUTTONS = 3;
    private static final int MAX_TITLE = 20;

    private WhatsAppPayloads() {}

    static Map<String, Object> text(String to, String body) {
        return envelope(to, "text", Map.of("body", body));
    }

    static Map<String, Object> buttons(String to, OutgoingMessage.Buttons message) {
        List<Map<String, Object>> buttons = message.buttons().stream()
                .limit(MAX_BUTTONS)
                .map(button -> Map.<String, Object>of(
                        "type", "reply", "reply", Map.of("id", button.id(), "title", title(button))))
                .toList();
        return envelope(
                to,
                "interactive",
                Map.of("type", "button", "body", Map.of("text", message.text()), "action", Map.of("buttons", buttons)));
    }

    static Map<String, Object> audio(String to, String mediaId) {
        return envelope(to, "audio", Map.of("id", mediaId));
    }

    static Map<String, Object> location(String to, OutgoingMessage.Location message) {
        return envelope(
                to,
                "location",
                Map.of(
                        "latitude",
                        message.point().lat(),
                        "longitude",
                        message.point().lng(),
                        "name",
                        message.label()));
    }

    static Map<String, Object> locationRequest(String to, String text) {
        return envelope(
                to,
                "interactive",
                Map.of(
                        "type",
                        "location_request_message",
                        "body",
                        Map.of("text", text),
                        "action",
                        Map.of("name", "send_location")));
    }

    static Map<String, Object> template(String to, OutgoingMessage.Template message) {
        List<Map<String, Object>> components = new ArrayList<>();
        OutgoingMessage.Location header = message.header();
        if (header != null) {
            components.add(headerComponent(header));
        }
        components.add(bodyComponent(message));
        components.addAll(buttonComponents(message));
        Map<String, Object> template = Map.of(
                "name", message.template().whatsappName(), "language", Map.of("code", "id"), "components", components);
        return envelope(to, "template", template);
    }

    private static Map<String, Object> headerComponent(OutgoingMessage.Location header) {
        Map<String, Object> location = Map.of(
                "latitude", header.point().lat(),
                "longitude", header.point().lng(),
                "name", header.label(),
                "address", header.label());
        return Map.of("type", "header", "parameters", List.of(Map.of("type", "location", "location", location)));
    }

    private static Map<String, Object> bodyComponent(OutgoingMessage.Template message) {
        List<Map<String, String>> parameters = message.parameters().stream()
                .map(parameter -> Map.of("type", "text", "text", parameter))
                .toList();
        return Map.of("type", "body", "parameters", parameters);
    }

    private static List<Map<String, Object>> buttonComponents(OutgoingMessage.Template message) {
        String url = message.urlParameter();
        if (url != null) {
            return List.of(Map.of(
                    "type",
                    "button",
                    "sub_type",
                    "url",
                    "index",
                    "0",
                    "parameters",
                    List.of(Map.of("type", "text", "text", url))));
        }
        return IntStream.range(0, message.quickReplies().size())
                .mapToObj(index -> Map.<String, Object>of(
                        "type",
                        "button",
                        "sub_type",
                        "quick_reply",
                        "index",
                        Integer.toString(index),
                        "parameters",
                        List.of(Map.of(
                                "type",
                                "payload",
                                "payload",
                                message.quickReplies().get(index).id()))))
                .toList();
    }

    private static Map<String, Object> envelope(String to, String type, Map<String, Object> content) {
        return Map.of(
                "messaging_product", "whatsapp", "recipient_type", "individual", "to", to, "type", type, type, content);
    }

    private static String title(ChatButton button) {
        return button.title().length() <= MAX_TITLE
                ? button.title()
                : button.title().substring(0, MAX_TITLE);
    }
}
