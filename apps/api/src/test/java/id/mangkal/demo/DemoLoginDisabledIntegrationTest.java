package id.mangkal.demo;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import id.mangkal.PostgisContainerTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

class DemoLoginDisabledIntegrationTest extends PostgisContainerTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void demoLoginIsOffByDefault() throws Exception {
        mvc.perform(get("/api/v1/auth/demo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accounts.length()").value(0));
        mvc.perform(post("/api/v1/auth/demo/ADMIN").with(csrf())).andExpect(status().isNotFound());
    }
}
