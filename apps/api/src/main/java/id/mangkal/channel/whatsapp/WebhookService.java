package id.mangkal.channel.whatsapp;

import id.mangkal.common.ApiException;
import id.mangkal.common.ErrorCode;
import id.mangkal.common.HmacSigner;
import id.mangkal.conversation.ConversationService;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

@Service
class WebhookService implements DisposableBean {

    private static final Logger LOG = LoggerFactory.getLogger(WebhookService.class);
    private static final String SIGNATURE_PREFIX = "sha256=";
    private static final String SUBSCRIBE = "subscribe";

    private final WhatsAppProperties properties;
    private final ConversationService conversations;
    private final JsonMapper json;
    private final ExecutorService workers = Executors.newVirtualThreadPerTaskExecutor();

    WebhookService(WhatsAppProperties properties, ConversationService conversations, JsonMapper json) {
        this.properties = properties;
        this.conversations = conversations;
        this.json = json;
    }

    String verify(String mode, String verifyToken, String challenge) {
        boolean isTokenValid = !properties.verifyToken().isBlank()
                && MessageDigest.isEqual(
                        properties.verifyToken().getBytes(StandardCharsets.UTF_8),
                        verifyToken.getBytes(StandardCharsets.UTF_8));
        if (!SUBSCRIBE.equals(mode) || !isTokenValid) {
            throw new ApiException(ErrorCode.FORBIDDEN);
        }
        return challenge;
    }

    void receive(String signature, String rawBody) {
        requireSignature(signature, rawBody.getBytes(StandardCharsets.UTF_8));
        WebhookPayload payload = parse(rawBody);
        workers.execute(() -> process(payload));
    }

    void process(WebhookPayload payload) {
        for (WebhookPayload.Value value : payload.values()) {
            listOf(value.statuses())
                    .forEach(status -> conversations.updateDeliveryStatus(
                            status.id(), status.status().toUpperCase(Locale.ROOT)));
            listOf(value.messages()).forEach(this::handleSafely);
        }
    }

    @Override
    public void destroy() {
        workers.close();
    }

    private void handleSafely(WebhookPayload.Message message) {
        try {
            conversations.handle(InboundMapper.toInbound(message));
        } catch (RuntimeException exception) {
            LOG.error("Inbound WhatsApp message {} could not be processed", message.id(), exception);
        }
    }

    private void requireSignature(String signature, byte[] body) {
        if (!properties.canReceive() || !signature.startsWith(SIGNATURE_PREFIX)) {
            throw new ApiException(ErrorCode.UNAUTHENTICATED);
        }
        String expected = signature.substring(SIGNATURE_PREFIX.length()).toLowerCase(Locale.ROOT);
        if (!new HmacSigner(properties.appSecret()).verifyHex(body, expected)) {
            throw new ApiException(ErrorCode.UNAUTHENTICATED);
        }
    }

    private WebhookPayload parse(String rawBody) {
        try {
            return json.readValue(rawBody, WebhookPayload.class);
        } catch (JacksonException exception) {
            throw ApiException.invalid("body", "Payload webhook tidak dikenali");
        }
    }

    private static <T> List<T> listOf(@Nullable List<T> items) {
        return items == null ? List.of() : items;
    }
}
