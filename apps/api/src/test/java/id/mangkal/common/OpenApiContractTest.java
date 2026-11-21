package id.mangkal.common;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import id.mangkal.PostgisContainerTest;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

class OpenApiContractTest extends PostgisContainerTest {

    private static final Path CONTRACT = Path.of(System.getProperty("mangkal.openapi.file", "docs/api/openapi.json"));

    @Autowired
    private MockMvc mvc;

    @Test
    void committedContractMatchesGeneratedContract() throws Exception {
        String generated = normalize(mvc.perform(get("/api/v1/openapi.json"))
                .andReturn()
                .getResponse()
                .getContentAsString(StandardCharsets.UTF_8));

        if (Boolean.getBoolean("mangkal.openapi.export")) {
            Files.createDirectories(CONTRACT.getParent());
            Files.writeString(CONTRACT, generated, StandardCharsets.UTF_8);
        }

        assertThat(CONTRACT)
                .as("Run ./gradlew :api:exportOpenApi and commit docs/api/openapi.json")
                .exists();
        assertThat(normalize(Files.readString(CONTRACT, StandardCharsets.UTF_8)))
                .isEqualTo(generated);
    }

    private static String normalize(String json) {
        return json.replace("\r\n", "\n").strip() + "\n";
    }
}
