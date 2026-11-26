package id.mangkal.channel.whatsapp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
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

class WhatsAppWebhookIntegrationTest extends PostgisContainerTest {

    private static final String SIGNATURE = "X-Hub-Signature-256";
    private static final Duration PROCESSING_TIMEOUT = Duration.ofSeconds(10);
    private static final long POLL_MILLIS = 100;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcClient jdbc;

    @Test
    void verificationEchoesChallengeOnlyForTheRightToken() throws Exception {
        mvc.perform(get("/webhooks/whatsapp")
                        .param("hub.mode", "subscribe")
                        .param("hub.verify_token", "test-verify-token")
                        .param("hub.challenge", "12345"))
                .andExpect(status().isOk())
                .andExpect(content().string("12345"));
        mvc.perform(get("/webhooks/whatsapp")
                        .param("hub.mode", "subscribe")
                        .param("hub.verify_token", "salah")
                        .param("hub.challenge", "12345"))
                .andExpect(status().isForbidden());
    }

    @Test
    void EC_11_WrongSignatureIsRejectedWithoutSideEffects() throws Exception {
        String body = payload("wamid.wrong-signature");

        mvc.perform(post("/webhooks/whatsapp")
                        .header(SIGNATURE, "sha256=" + "0".repeat(64))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized());

        assertThat(messagesWith("wamid.wrong-signature")).isZero();
    }

    @Test
    void EC_10_RedeliveredMessageIsProcessedOnce() throws Exception {
        String body = payload("wamid.duplicate");

        send(body);
        send(body);

        awaitMessage("wamid.duplicate");
        assertThat(messagesWith("wamid.duplicate")).isEqualTo(1);
    }

    private void send(String body) throws Exception {
        mvc.perform(post("/webhooks/whatsapp")
                        .header(SIGNATURE, "sha256=" + new HmacSigner(WHATSAPP_SECRET).signHex(body))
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

    private static String payload(String messageId) {
        return """
                {"object":"whatsapp_business_account","entry":[{"id":"1","changes":[{"field":"messages","value":{
                "messaging_product":"whatsapp","metadata":{"phone_number_id":"1"},
                "messages":[{"from":"6281299990000","id":"%s","timestamp":"1764036000","type":"text",
                "text":{"body":"halo"}}]}}]}]}
                """.formatted(messageId);
    }
}
