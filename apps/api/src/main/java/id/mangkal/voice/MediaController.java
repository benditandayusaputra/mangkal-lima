package id.mangkal.voice;

import id.mangkal.common.ApiException;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/media")
class MediaController {

    @GetMapping(path = "/audio/{id}.ogg", produces = "audio/ogg")
    byte[] audio(@PathVariable UUID id, @RequestParam long exp, @RequestParam String sig) {
        throw ApiException.notImplemented();
    }
}
