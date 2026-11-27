package id.mangkal.admin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import id.mangkal.PostgisContainerTest;
import id.mangkal.TestFixtures;
import id.mangkal.geo.H3Grid;
import jakarta.servlet.http.Cookie;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

class AdminPartnerIntegrationTest extends PostgisContainerTest {

    private static final String PARTNERS = "/api/v1/admin/partners";
    private static final String PASSWORD = "kata-sandi-admin-aman-sekali";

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
    void partnerKeepsShelterAndCapacityAcrossEdits() throws Exception {
        Cookie admin = signInAdmin();
        String created = mvc.perform(post(PARTNERS)
                        .with(csrf())
                        .cookie(admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(partnerJson("Teras Warung Bu Siti")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sheltered").value(true))
                .andExpect(jsonPath("$.capacity").value(3))
                .andReturn()
                .getResponse()
                .getContentAsString();
        String id = JsonPath.read(created, "$.stopPointId");

        mvc.perform(get(PARTNERS).cookie(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[?(@.stopPointId == '" + id + "')].capacity", hasItem(3)));

        mvc.perform(put(PARTNERS + "/" + id)
                        .with(csrf())
                        .cookie(admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(partnerJson("Teras Warung Bu Siti Baru")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.label").value("Teras Warung Bu Siti Baru"))
                .andExpect(jsonPath("$.sheltered").value(true))
                .andExpect(jsonPath("$.capacity").value(3));
    }

    private Cookie signInAdmin() throws Exception {
        String email = "admin-" + UUID.randomUUID() + "@mangkal.id";
        jdbc.sql("""
                insert into app_users (id, email, role, display_name, password_hash, passkey_required)
                values (:id, :email, 'ADMIN', 'Admin', :hash, false)
                """)
                .param("id", UUID.randomUUID())
                .param("email", email)
                .param("hash", encoder.encode(PASSWORD))
                .update();
        MvcResult result = mvc.perform(post("/api/v1/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + PASSWORD + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        Cookie cookie = result.getResponse().getCookie("MANGKAL_SESSION");
        assertThat(cookie).as("session cookie").isNotNull();
        return cookie;
    }

    private static String partnerJson(String label) {
        return """
                {"label":"%s","location":{"lat":%s,"lng":%s},"sheltered":true,"capacity":3,
                 "ownerName":"Bu Siti","contact":null,"openFrom":"06:00","openTo":"14:00","feePerDay":5000,
                 "note":null,"active":true}
                """.formatted(label, TestFixtures.TEBET.lat(), TestFixtures.TEBET.lng());
    }
}
