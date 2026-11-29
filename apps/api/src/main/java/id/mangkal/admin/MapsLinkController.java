package id.mangkal.admin;

import id.mangkal.geo.GeoPoint;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/maps-links")
class MapsLinkController {

    private final MapsLinkService links;

    MapsLinkController(MapsLinkService links) {
        this.links = links;
    }

    @PostMapping("/resolve")
    GeoPoint resolve(@Valid @RequestBody MapsLinkRequest request) {
        return links.resolve(request.url());
    }
}
