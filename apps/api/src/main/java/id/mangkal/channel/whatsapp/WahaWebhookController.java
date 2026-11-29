package id.mangkal.channel.whatsapp;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/webhooks/waha")
class WahaWebhookController {

    private final WahaWebhookService webhooks;

    WahaWebhookController(WahaWebhookService webhooks) {
        this.webhooks = webhooks;
    }

    @PostMapping
    void receive(@RequestHeader("X-Webhook-Hmac") String signature, @RequestBody String rawBody) {
        webhooks.receive(signature, rawBody);
    }
}
