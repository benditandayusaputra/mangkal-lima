package id.mangkal.companion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import id.mangkal.PostgisContainerTest;
import id.mangkal.TestFixtures;
import id.mangkal.geo.H3Grid;
import jakarta.servlet.http.Cookie;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

class CompanionFlowIntegrationTest extends PostgisContainerTest {

    private static final String SESSION_COOKIE = "MANGKAL_SESSION";
    private static final AtomicInteger CLIENTS = new AtomicInteger();
    private static final String PASSWORD = "kata-sandi-pendamping-aman";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcClient jdbc;

    @Autowired
    private H3Grid grid;

    @Autowired
    private PasswordEncoder encoder;

    @BeforeEach
    void seed() {
        TestFixtures.seedTebet(jdbc, grid);
    }

    @Test
    void EC_19_CompanionCannotSeeAnotherCompanionsVendor() throws Exception {
        Cookie owner = registerCompanion();
        Cookie stranger = registerCompanion();
        String vendorId = registerVendor(owner, "Pak Darto");

        mvc.perform(get("/api/v1/companion/vendors/" + vendorId).cookie(owner)).andExpect(status().isOk());
        mvc.perform(get("/api/v1/companion/vendors/" + vendorId).cookie(stranger))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
        mvc.perform(post("/api/v1/companion/vendors/" + vendorId + "/login-link")
                        .with(csrf())
                        .with(uniqueClientAddress())
                        .cookie(stranger))
                .andExpect(status().isNotFound());
    }

    @Test
    void EC_18_LoginLinkWorksOnceThenExpires() throws Exception {
        Cookie companion = registerCompanion();
        String vendorId = registerVendor(companion, "Bu Narti");
        String link = mvc.perform(post("/api/v1/companion/vendors/" + vendorId + "/login-link")
                        .with(csrf())
                        .with(uniqueClientAddress())
                        .cookie(companion))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.qrSvg").value(startsWith("<svg")))
                .andReturn()
                .getResponse()
                .getContentAsString();
        String token = JsonPath.<String>read(link, "$.url").replaceAll(".*/m/", "");

        MvcResult first = consume(token).andExpect(status().isOk()).andReturn();
        consume(token).andExpect(status().isGone()).andExpect(jsonPath("$.code").value("LINK_EXPIRED"));

        Cookie vendor = sessionOf(first);
        mvc.perform(get("/api/v1/me/settings").cookie(vendor))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.product").value("KOPI"));
    }

    @Test
    void companionAddsThenRemovesWhatsappNumberAndConsent() throws Exception {
        Cookie companion = registerCompanion();
        String vendorId = registerVendor(companion, "Bu Sumi");
        mvc.perform(get("/api/v1/companion/vendors/" + vendorId).cookie(companion))
                .andExpect(jsonPath("$.consentWhatsapp").value(false));

        updateVendor(companion, vendorId, "{\"waPhone\":\"+6281234567890\",\"consentWhatsapp\":true}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.waPhone").value("+6281234567890"))
                .andExpect(jsonPath("$.consentWhatsapp").value(true));

        updateVendor(companion, vendorId, "{\"removeWaPhone\":true,\"consentWhatsapp\":false}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.waPhone").value(nullValue()))
                .andExpect(jsonPath("$.consentWhatsapp").value(false));

        Integer revoked = jdbc.sql("""
                        select count(*) from consents
                        where vendor_id = :vendor and kind = 'WHATSAPP' and revoked_at is not null
                        """)
                .param("vendor", UUID.fromString(vendorId))
                .query(Integer.class)
                .single();
        assertThat(revoked).isEqualTo(1);
    }

    @Test
    void tomorrowsPlanPreviewIsNotSaved() throws Exception {
        Cookie companion = registerCompanion();
        Cookie stranger = registerCompanion();
        String vendorId = registerVendor(companion, "Bu Tini");
        LocalDate tomorrow = LocalDate.now(ZoneId.of("Asia/Jakarta")).plusDays(1);

        mvc.perform(get("/api/v1/companion/vendors/" + vendorId + "/plan/preview")
                        .cookie(companion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.date").value(tomorrow.toString()));
        mvc.perform(get("/api/v1/companion/vendors/" + vendorId + "/plan/preview")
                        .cookie(stranger))
                .andExpect(status().isNotFound());

        Integer saved = jdbc.sql("select count(*) from daily_plans where vendor_id = :vendor and plan_date = :date")
                .param("vendor", UUID.fromString(vendorId))
                .param("date", tomorrow)
                .query(Integer.class)
                .single();
        assertThat(saved).isZero();
    }

    @Test
    void replacingAndRemovingTheNumberAtOnceIsRejected() throws Exception {
        Cookie companion = registerCompanion();
        String vendorId = registerVendor(companion, "Pak Udin");

        updateVendor(companion, vendorId, "{\"waPhone\":\"+6281234567890\",\"removeWaPhone\":true}")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.errors[0].field").value("removeWaPhone"));
    }

    @Test
    void EC_01_HomeOutsideServiceAreaIsRejected() throws Exception {
        Cookie companion = registerCompanion();

        mvc.perform(post("/api/v1/companion/vendors")
                        .with(csrf())
                        .with(uniqueClientAddress())
                        .cookie(companion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vendorJson("Pak Jauh", -6.9, 107.6)))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("OUTSIDE_SERVICE_AREA"));
    }

    @Test
    void EC_34_AdminWithPasskeyCannotUsePassword() throws Exception {
        String email = "admin-" + UUID.randomUUID() + "@mangkal.id";
        jdbc.sql("""
                insert into app_users (id, email, role, display_name, password_hash, passkey_required)
                values (:id, :email, 'ADMIN', 'Admin', :hash, true)
                """)
                .param("id", UUID.randomUUID())
                .param("email", email)
                .param("hash", encoder.encode(PASSWORD))
                .update();

        mvc.perform(post("/api/v1/auth/login")
                        .with(csrf())
                        .with(uniqueClientAddress())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + PASSWORD + "\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("PASSKEY_REQUIRED"));
    }

    @Test
    void sessionCookieIsHttpOnlySecureAndLax() throws Exception {
        MvcResult result = mvc.perform(post("/api/v1/auth/register")
                        .with(csrf())
                        .with(uniqueClientAddress())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"cookie-" + UUID.randomUUID() + "@mangkal.id\",\"password\":\"" + PASSWORD
                                + "\",\"displayName\":\"Rina\"}"))
                .andExpect(status().isCreated())
                .andReturn();

        assertThat(result.getResponse().getHeaders("Set-Cookie"))
                .anyMatch(header -> header.startsWith(SESSION_COOKIE + "=")
                        && header.contains("HttpOnly")
                        && header.contains("Secure")
                        && header.contains("SameSite=Lax"));
    }

    @Test
    void commonPasswordIsRejectedAtRegistration() throws Exception {
        mvc.perform(post("/api/v1/auth/register")
                        .with(csrf())
                        .with(uniqueClientAddress())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                "{\"email\":\"umum@mangkal.id\",\"password\":\"1234567890\",\"displayName\":\"Rina\"}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.errors[0].field").value("password"));
    }

    private ResultActions updateVendor(Cookie companion, String vendorId, String json) throws Exception {
        return mvc.perform(patch("/api/v1/companion/vendors/" + vendorId)
                .with(csrf())
                .with(uniqueClientAddress())
                .cookie(companion)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    private ResultActions consume(String token) throws Exception {
        return mvc.perform(post("/api/v1/auth/link/consume")
                .with(csrf())
                .with(uniqueClientAddress())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"token\":\"" + token + "\"}"));
    }

    private Cookie registerCompanion() throws Exception {
        String email = "pendamping-" + UUID.randomUUID() + "@mangkal.id";
        MvcResult result = mvc.perform(post("/api/v1/auth/register")
                        .with(csrf())
                        .with(uniqueClientAddress())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + PASSWORD
                                + "\",\"displayName\":\"Rina\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("COMPANION"))
                .andReturn();
        return sessionOf(result);
    }

    private String registerVendor(Cookie companion, String nickname) throws Exception {
        String body = mvc.perform(post("/api/v1/companion/vendors")
                        .with(csrf())
                        .with(uniqueClientAddress())
                        .cookie(companion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vendorJson(nickname, TestFixtures.TEBET.lat(), TestFixtures.TEBET.lng())))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    private static String vendorJson(String nickname, double lat, double lng) {
        return """
                {"nickname":"%s","product":"KOPI","vehicle":"SEPEDA","ageGroup":"AGE_60_PLUS",
                 "home":{"lat":%s,"lng":%s},"workStart":"06:00","workEnd":"14:00",
                 "workDays":["MONDAY","TUESDAY","WEDNESDAY","THURSDAY","FRIDAY","SATURDAY","SUNDAY"],
                 "waPhone":null,"sendToCompanion":false,"consentDataProcessing":true,"consentWhatsapp":false,
                 "consentPilotStudy":false}
                """.formatted(nickname, lat, lng);
    }

    private static RequestPostProcessor uniqueClientAddress() {
        int suffix = CLIENTS.incrementAndGet() % 250 + 1;
        return request -> {
            request.setRemoteAddr("198.51.100." + suffix);
            return request;
        };
    }

    private static Cookie sessionOf(MvcResult result) {
        Cookie cookie = result.getResponse().getCookie(SESSION_COOKIE);
        assertThat(cookie).as("session cookie").isNotNull();
        return cookie;
    }
}
