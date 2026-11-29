package id.mangkal.admin;

import id.mangkal.common.ApiException;
import id.mangkal.geo.GeoPoint;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
class MapsLinkService {

    private static final int MAX_REDIRECTS = 3;
    private static final String FIELD = "url";

    private final RestClient http;

    MapsLinkService(RestClient http) {
        this.http = http;
    }

    GeoPoint resolve(String link) {
        Optional<GeoPoint> direct = MapsLinkParser.point(link);
        if (direct.isPresent()) return direct.get();
        URI uri = parse(link);
        for (int hop = 0; hop < MAX_REDIRECTS && MapsLinkParser.isShort(uri); hop++) {
            uri = follow(uri);
            Optional<GeoPoint> found = MapsLinkParser.point(uri.toString());
            if (found.isPresent()) return found.get();
        }
        throw ApiException.invalid(FIELD, "Koordinat tidak ditemukan di link ini.");
    }

    private URI follow(URI uri) {
        @Nullable URI location = redirectOf(uri);
        if (location == null || !MapsLinkParser.isMap(location)) {
            throw ApiException.invalid(FIELD, "Link tidak mengarah ke Google Maps.");
        }
        return location;
    }

    private @Nullable URI redirectOf(URI uri) {
        try {
            ResponseEntity<Void> response = http.get().uri(uri).retrieve().toBodilessEntity();
            return response.getHeaders().getLocation();
        } catch (RestClientException failure) {
            throw ApiException.invalid(FIELD, "Link belum bisa dibuka. Coba salin URL lengkapnya.");
        }
    }

    private static URI parse(String link) {
        try {
            URI uri = new URI(link.strip());
            if (!MapsLinkParser.isMap(uri)) throw ApiException.invalid(FIELD, "Bukan link Google Maps.");
            return uri;
        } catch (URISyntaxException invalid) {
            throw ApiException.invalid(FIELD, "Link tidak valid.");
        }
    }
}
