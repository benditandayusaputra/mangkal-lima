package id.mangkal.channel.whatsapp;

import id.mangkal.common.ApiException;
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

    @GetMapping
    String verify(
            @RequestParam("hub.mode") String mode,
            @RequestParam("hub.verify_token") String verifyToken,
            @RequestParam("hub.challenge") String challenge) {
        throw ApiException.notImplemented();
    }

    @PostMapping
    void receive(@RequestHeader("X-Hub-Signature-256") String signature, @RequestBody String rawBody) {
        throw ApiException.notImplemented();
    }
}
