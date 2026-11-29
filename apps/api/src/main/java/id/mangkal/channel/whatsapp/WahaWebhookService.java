package id.mangkal.channel.whatsapp;

import id.mangkal.common.ApiException;
import id.mangkal.common.ErrorCode;
import id.mangkal.common.HmacSigner;
import id.mangkal.conversation.ConversationService;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

@Service
class WahaWebhookService implements DisposableBean {

    private static final Logger LOG = LoggerFactory.getLogger(WahaWebhookService.class);

    private final WahaProperties properties;
    private final WahaClient client;
    private final ConversationService conversations;
    private final JsonMapper json;
    private final ExecutorService workers = Executors.newVirtualThreadPerTaskExecutor();

    WahaWebhookService(
            WahaProperties properties, WahaClient client, ConversationService conversations, JsonMapper json) {
        this.properties = properties;
        this.client = client;
        this.conversations = conversations;
        this.json = json;
    }

    void receive(String signature, String rawBody) {
        requireSignature(signature, rawBody.getBytes(StandardCharsets.UTF_8));
        WahaEvent event = parse(rawBody);
        WahaEvent.Message message = event.payload();
        if (event.isPersonalMessage() && message != null) {
            workers.execute(() -> handleSafely(message));
        }
    }

    @Override
    public void destroy() {
        workers.close();
    }

    private void handleSafely(WahaEvent.Message message) {
        try {
            senderOf(message)
                    .map(sender -> WahaInbound.toInbound(message, sender))
                    .ifPresentOrElse(
                            conversations::handle,
                            () -> LOG.warn("Sender of WhatsApp message {} could not be resolved", message.id()));
        } catch (RuntimeException exception) {
            LOG.error("Inbound WhatsApp message {} could not be processed", message.id(), exception);
        }
    }

    private Optional<String> senderOf(WahaEvent.Message message) {
        return message.isFromLinkedId() ? client.phoneOfLid(message.from()) : Optional.of(message.from());
    }

    private void requireSignature(String signature, byte[] body) {
        if (!properties.canReceive()) {
            throw new ApiException(ErrorCode.UNAUTHENTICATED);
        }
        HmacSigner signer = new HmacSigner(properties.webhookSecret(), HmacSigner.SHA512);
        if (!signer.verifyHex(body, signature.toLowerCase(Locale.ROOT))) {
            throw new ApiException(ErrorCode.UNAUTHENTICATED);
        }
    }

    private WahaEvent parse(String rawBody) {
        try {
            return json.readValue(rawBody, WahaEvent.class);
        } catch (JacksonException exception) {
            throw ApiException.invalid("body", "Payload webhook tidak dikenali");
        }
    }
}
