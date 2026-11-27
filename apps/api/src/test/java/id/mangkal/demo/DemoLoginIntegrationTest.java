package id.mangkal.demo;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import id.mangkal.PostgisContainerTest;
import id.mangkal.TestFixtures;
import id.mangkal.data.BaseScoreJob;
import id.mangkal.geo.H3Grid;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@TestPropertySource(properties = "mangkal.demo-login.enabled=true")
class DemoLoginIntegrationTest extends PostgisContainerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcClient jdbc;

    @Autowired
    private H3Grid grid;

    @Autowired
    private BaseScoreJob baseScores;

    @BeforeEach
    void seed() {
        TestFixtures.seedTebet(jdbc, grid);
    }

    @Test
    void listsTheDemoAccounts() throws Exception {
        mvc.perform(get("/api/v1/auth/demo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accounts[0]").value("VENDOR"))
                .andExpect(jsonPath("$.accounts.length()").value(3));
    }

    @Test
    void demoVendorSignsInWithTodaysPlanAndStaysTheSameVendor() throws Exception {
        baseScores.run();
        MvcResult first = signIn("VENDOR")
                .andExpect(jsonPath("$.role").value("VENDOR"))
                .andExpect(jsonPath("$.displayName").value("Pak Darto"))
                .andReturn();
        String vendorId = com.jayway.jsonpath.JsonPath.read(first.getResponse().getContentAsString(), "$.vendorId");
        Cookie session = first.getResponse().getCookie("MANGKAL_SESSION");

        mvc.perform(get("/api/v1/me/plan").cookie(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.stops").isNotEmpty());
        mvc.perform(post("/api/v1/me/day-off").with(csrf()).cookie(session)).andExpect(status().isOk());
        Cookie again = signIn("VENDOR")
                .andExpect(jsonPath("$.vendorId").value(vendorId))
                .andReturn()
                .getResponse()
                .getCookie("MANGKAL_SESSION");
        mvc.perform(get("/api/v1/me/plan").cookie(again))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void demoCompanionSeesTheDemoVendor() throws Exception {
        signIn("VENDOR");
        Cookie session = signIn("COMPANION")
                .andExpect(jsonPath("$.role").value("COMPANION"))
                .andReturn()
                .getResponse()
                .getCookie("MANGKAL_SESSION");

        mvc.perform(get("/api/v1/companion/vendors").cookie(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[?(@.nickname == 'Pak Darto')]").exists());
    }

    @Test
    void demoAdminNeedsNoPasskeySetup() throws Exception {
        Cookie session = signIn("ADMIN")
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andExpect(jsonPath("$.passkeyRequired").value(false))
                .andReturn()
                .getResponse()
                .getCookie("MANGKAL_SESSION");

        mvc.perform(get("/api/v1/admin/metrics").cookie(session)).andExpect(status().isOk());
    }

    private org.springframework.test.web.servlet.ResultActions signIn(String account) throws Exception {
        return mvc.perform(post("/api/v1/auth/demo/" + account).with(csrf())).andExpect(status().isOk());
    }
}
