package id.mangkal.channel.whatsapp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import id.mangkal.PostgisContainerTest;
import id.mangkal.common.HmacSigner;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;

class WahaWebhookIntegrationTest extends PostgisContainerTest {

    private static final String SIGNATURE = "X-Webhook-Hmac";
    private static final Duration PROCESSING_TIMEOUT = Duration.ofSeconds(10);
    private static final long POLL_MILLIS = 100;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcClient jdbc;

    @Test
    void wrongSignatureIsRejectedWithoutSideEffects() throws Exception {
        String body = payload("waha.wrong-signature", false);

        mvc.perform(post("/webhooks/waha")
                        .header(SIGNATURE, "0".repeat(128))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized());

        assertThat(messagesWith("waha.wrong-signature")).isZero();
    }

    @Test
    void redeliveredMessageIsProcessedOnce() throws Exception {
        String body = payload("waha.duplicate", false);

        send(body);
        send(body);

        awaitMessage("waha.duplicate");
        assertThat(messagesWith("waha.duplicate")).isEqualTo(1);
    }

    @Test
    void ownMessagesAreIgnored() throws Exception {
        send(payload("waha.from-me", true));

        assertThat(messagesWith("waha.from-me")).isZero();
    }

    private void send(String body) throws Exception {
        mvc.perform(post("/webhooks/waha")
                        .header(SIGNATURE, new HmacSigner(WAHA_SECRET, HmacSigner.SHA512).signHex(body))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());
    }

    private void awaitMessage(String providerId) throws InterruptedException {
        Instant deadline = Instant.now().plus(PROCESSING_TIMEOUT);
        while (messagesWith(providerId) == 0 && Instant.now().isBefore(deadline)) {
            Thread.sleep(POLL_MILLIS);
        }
    }

    private int messagesWith(String providerId) {
        return jdbc.sql("select count(*) from messages where provider_message_id = :id")
                .param("id", providerId)
                .query(Integer.class)
                .single();
    }

    private static String payload(String messageId, boolean fromMe) {
        return """
                {"id":"evt_1","timestamp":1764036000000,"event":"message","session":"default","payload":{
                "id":"%s","timestamp":1764036000,"from":"6281299990001@c.us","fromMe":%s,"body":"halo",
                "hasMedia":false}}
                """.formatted(messageId, fromMe);
    }
}
