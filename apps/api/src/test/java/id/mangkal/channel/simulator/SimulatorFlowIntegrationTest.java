package id.mangkal.channel.simulator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import id.mangkal.PostgisContainerTest;
import id.mangkal.TestFixtures;
import id.mangkal.data.BaseScoreJob;
import id.mangkal.geo.H3Grid;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

class SimulatorFlowIntegrationTest extends PostgisContainerTest {

    private static final String TOKEN = "X-Sim-Token";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcClient jdbc;

    @Autowired
    private H3Grid grid;

    @Autowired
    private BaseScoreJob baseScores;

    private static boolean isSeeded;

    @BeforeEach
    void seed() {
        if (!isSeeded) {
            TestFixtures.seedTebet(jdbc, grid);
            baseScores.run();
            isSeeded = true;
        }
    }

    @ParameterizedTest
    @EnumSource(SimPersona.class)
    void everyPersonaStartsASession(SimPersona persona) throws Exception {
        mvc.perform(post("/api/v1/sim/sessions")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"persona\":\"" + persona.name() + "\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.persona").value(persona.name()));
    }

    @Test
    void EC_24_FullSimulatedDayReachesSummary() throws Exception {
        Session session = start();

        String morning = advance(session, "MORNING");
        assertThat(JsonPath.<List<String>>read(morning, "$.messages[*].kind")).contains("TEMPLATE");

        String stopEnd = advance(session, "STOP_END");
        List<String> reportButtons = JsonPath.read(stopEnd, "$.messages[*].buttons[*].id");
        String sepi = reportButtons.stream()
                .filter(id -> id.endsWith(":-1"))
                .findFirst()
                .orElseThrow();

        String reported = input(session, sepi);
        List<String> reasonButtons = JsonPath.read(reported, "$.messages[*].buttons[*].id");
        assertThat(reasonButtons).anyMatch(id -> id.endsWith(":BANYAK_SAINGAN"));

        input(
                session,
                reasonButtons.stream()
                        .filter(id -> id.endsWith(":BANYAK_SAINGAN"))
                        .findFirst()
                        .orElseThrow());
        input(session, sepi);
        assertThat(reasonsOf(session)).containsExactly("BANYAK_SAINGAN");

        String finished = "";
        for (int step = 0; step < 6; step++) {
            finished = advance(session, "STOP_END");
        }
        assertThat(JsonPath.<Boolean>read(finished, "$.dayFinished")).isTrue();
    }

    @Test
    void EC_23_EachTabGetsItsOwnSession() throws Exception {
        Session first = start();
        Session second = start();

        assertThat(first.id()).isNotEqualTo(second.id());
        mvc.perform(get("/api/v1/sim/sessions/" + first.id()).header(TOKEN, second.token()))
                .andExpect(status().isNotFound());
    }

    @Test
    void listenWithoutSpeechServiceFallsBackToTextSchedule() throws Exception {
        Session session = start();
        advance(session, "MORNING");

        String listened = input(session, "LISTEN");

        assertThat(JsonPath.<List<String>>read(listened, "$.messages[*].kind")).contains("TEXT", "BUTTONS");
    }

    private List<String> reasonsOf(Session session) {
        return jdbc.sql("""
                        select r.reason from reports r join sim_sessions s on s.vendor_id = r.vendor_id
                        where s.id = cast(:session as uuid)
                        """).param("session", session.id()).query(String.class).list();
    }

    private Session start() throws Exception {
        MvcResult result = mvc.perform(post("/api/v1/sim/sessions")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"persona\":\"PAK_DARTO\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();
        String body = result.getResponse().getContentAsString();
        return new Session(JsonPath.read(body, "$.id"), JsonPath.read(body, "$.token"));
    }

    private String advance(Session session, String target) throws Exception {
        return mvc.perform(post("/api/v1/sim/sessions/" + session.id() + "/clock")
                        .with(csrf())
                        .header(TOKEN, session.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"target\":\"" + target + "\"}"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
    }

    private String input(Session session, String button) throws Exception {
        return mvc.perform(post("/api/v1/sim/sessions/" + session.id() + "/inputs")
                        .with(csrf())
                        .header(TOKEN, session.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"BUTTON\",\"payload\":\"" + button + "\"}"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
    }

    private record Session(String id, String token) {}
}
