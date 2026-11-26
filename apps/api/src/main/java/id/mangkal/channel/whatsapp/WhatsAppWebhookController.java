package id.mangkal.channel.whatsapp;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/webhooks/whatsapp")
class WhatsAppWebhookController {

    private final WebhookService webhooks;

    WhatsAppWebhookController(WebhookService webhooks) {
        this.webhooks = webhooks;
    }

    @GetMapping
    String verify(
            @RequestParam("hub.mode") String mode,
            @RequestParam("hub.verify_token") String verifyToken,
            @RequestParam("hub.challenge") String challenge) {
        return webhooks.verify(mode, verifyToken, challenge);
    }

    @PostMapping
    void receive(@RequestHeader("X-Hub-Signature-256") String signature, @RequestBody String rawBody) {
        webhooks.receive(signature, rawBody);
    }
}
