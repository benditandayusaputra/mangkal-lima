package id.mangkal;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@SpringBootTest(
        properties = {
            "mangkal.app-base-url=http://localhost:5173",
            "mangkal.jobs.enabled=false",
            "mangkal.media.signing-key=test-media-signing-key",
            "mangkal.media.directory=build/test-media",
            "mangkal.whatsapp.app-secret=" + PostgisContainerTest.WHATSAPP_SECRET,
            "mangkal.whatsapp.verify-token=test-verify-token",
            "mangkal.whatsapp.waha.webhook-secret=" + PostgisContainerTest.WAHA_SECRET
        })
@AutoConfigureMockMvc
public abstract class PostgisContainerTest {

    protected static final String WHATSAPP_SECRET = "test-whatsapp-secret";
    protected static final String WAHA_SECRET = "test-waha-secret";

    private static final PostgreSQLContainer POSTGIS = new PostgreSQLContainer(
            DockerImageName.parse("postgis/postgis:16-3.4").asCompatibleSubstituteFor("postgres"));

    static {
        POSTGIS.start();
    }

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGIS::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGIS::getUsername);
        registry.add("spring.datasource.password", POSTGIS::getPassword);
    }
}
