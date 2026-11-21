package id.mangkal.common;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;

import id.mangkal.PostgisContainerTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.annotation.DirtiesContext.ClassMode;
import org.springframework.test.web.servlet.MockMvc;

@DirtiesContext(classMode = ClassMode.BEFORE_CLASS)
class CsrfCookieTest extends PostgisContainerTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void firstRequestReceivesReadableCsrfCookie() throws Exception {
        mvc.perform(get("/api/v1/map/meta"))
                .andExpect(cookie().exists("XSRF-TOKEN"))
                .andExpect(cookie().httpOnly("XSRF-TOKEN", false));
    }
}
