package id.mangkal.admin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;

import id.mangkal.common.ApiException;
import id.mangkal.geo.GeoPoint;
import java.net.URI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class MapsLinkServiceTest {

    private static final String SHORT_LINK = "https://maps.app.goo.gl/AbCdEf";

    private MockRestServiceServer server;
    private MapsLinkService links;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        links = new MapsLinkService(builder.build());
    }

    @Test
    void fullLinkIsReadWithoutCallingOut() {
        GeoPoint point = links.resolve(
                "https://www.google.com/maps/place/SDN/@-6.2330,106.8480,17z/data=!3m1!8m2!3d-6.2321!4d106.8497");

        assertThat(point).isEqualTo(new GeoPoint(-6.2321, 106.8497));
        server.verify();
    }

    @Test
    void shortLinkFollowsTheRedirectToGoogleMaps() {
        server.expect(requestTo(SHORT_LINK))
                .andRespond(withStatus(HttpStatus.FOUND)
                        .headers(redirectTo("https://www.google.com/maps/search/-6.2297,+106.8532?entry=tts")));

        assertThat(links.resolve(SHORT_LINK)).isEqualTo(new GeoPoint(-6.2297, 106.8532));
        server.verify();
    }

    @Test
    void redirectOutsideGoogleMapsIsRejected() {
        server.expect(requestTo(SHORT_LINK))
                .andRespond(withStatus(HttpStatus.FOUND).headers(redirectTo("https://evil.example/@-6.2,106.8")));

        assertThatThrownBy(() -> links.resolve(SHORT_LINK))
                .isInstanceOf(ApiException.class)
                .hasMessage("VALIDATION_FAILED");
    }

    @Test
    void otherSitesAreNeverFetched() {
        assertThatThrownBy(() -> links.resolve("https://example.com/maps"))
                .isInstanceOf(ApiException.class)
                .hasMessage("VALIDATION_FAILED");
        server.verify();
    }

    private static HttpHeaders redirectTo(String location) {
        HttpHeaders headers = new HttpHeaders();
        headers.setLocation(URI.create(location));
        return headers;
    }
}
