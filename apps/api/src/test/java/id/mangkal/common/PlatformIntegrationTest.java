package id.mangkal.common;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import id.mangkal.PostgisContainerTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

class PlatformIntegrationTest extends PostgisContainerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcClient jdbc;

    @Test
    void healthIsUpAgainstPostgis() throws Exception {
        mvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void migrationsCreateSchemaWithPostgis() {
        String postgisVersion =
                jdbc.sql("select postgis_version()").query(String.class).single();
        Integer sessionTables = jdbc.sql(
                        "select count(*) from information_schema.tables where table_name in ('spring_session', 'vendors')")
                .query(Integer.class)
                .single();

        assertThat(postgisVersion).isNotBlank();
        assertThat(sessionTables).isEqualTo(2);
    }

    @Test
    void actuatorExposesOnlyHealth() throws Exception {
        mvc.perform(get("/actuator/env")).andExpect(status().isUnauthorized());
    }

    @Test
    void anonymousVendorRequestIsUnauthenticatedProblem() throws Exception {
        mvc.perform(get("/api/v1/me/plan"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
    }

    @Test
    @WithMockUser(roles = "VENDOR")
    void vendorCannotReachAdminEndpoints() throws Exception {
        mvc.perform(get("/api/v1/admin/metrics"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCannotReachSuperadminEndpoints() throws Exception {
        mvc.perform(get("/api/v1/admin/users")).andExpect(status().isForbidden());
    }

    @Test
    void mutatingRequestWithoutCsrfIsRejected() throws Exception {
        mvc.perform(post("/api/v1/sim/sessions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"persona\":\"PAK_DARTO\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void unknownSimulatorSessionIsNotFoundProblem() throws Exception {
        mvc.perform(get("/api/v1/sim/sessions/00000000-0000-7000-8000-000000000000")
                        .header("X-Sim-Token", "wrong"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andExpect(jsonPath("$.title").value("Data tidak ditemukan"));
    }

    @Test
    void invalidBodyReturnsValidationProblemWithFieldErrors() throws Exception {
        mvc.perform(post("/api/v1/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"bukan-email\",\"password\":\"pendek\",\"displayName\":\"Rina\"}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors[*].field", org.hamcrest.Matchers.hasItems("email", "password")));
    }

    @Test
    void anonymousHeatMapRequestIsUnauthenticatedProblem() throws Exception {
        mvc.perform(get("/api/v1/map/heat")
                        .param("product", "KOPI")
                        .param("dayType", "WEEKDAY")
                        .param("hour", "10"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
    }

    @Test
    void anonymousMapMetaStaysPublic() throws Exception {
        mvc.perform(get("/api/v1/map/meta")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "COMPANION")
    void invalidQueryParameterReturnsValidationProblem() throws Exception {
        mvc.perform(get("/api/v1/map/heat")
                        .param("product", "KOPI")
                        .param("dayType", "WEEKDAY")
                        .param("hour", "24"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
    }

    @Test
    void unknownJsonPropertyIsRejected() throws Exception {
        mvc.perform(post("/api/v1/sim/sessions")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"persona\":\"PAK_DARTO\",\"role\":\"ADMIN\"}"))
                .andExpect(status().isUnprocessableContent());
    }

    @Test
    void responsesCarrySecurityHeaders() throws Exception {
        mvc.perform(get("/api/v1/map/meta"))
                .andExpect(header().string("Content-Security-Policy", containsString("frame-ancestors 'none'")))
                .andExpect(header().string(
                                "Content-Security-Policy",
                                containsString("connect-src 'self' https://tiles.openfreemap.org")))
                .andExpect(header().string("Permissions-Policy", containsString("publickey-credentials-get=(self)")))
                .andExpect(header().string("Referrer-Policy", "strict-origin-when-cross-origin"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"));
    }

    @Test
    void openApiContractIsPublic() throws Exception {
        mvc.perform(get("/api/v1/openapi.json")).andExpect(status().isOk());
    }
}
