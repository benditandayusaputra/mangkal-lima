package id.mangkal.data;

import id.mangkal.scoring.ProductAffinity;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.source.ConfigurationPropertySources;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.PropertySource;
import org.springframework.core.io.ClassPathResource;

@Configuration(proxyBeanMethods = false)
class ModelConfig {

    private static final String PARAMS = "model/params.yml";
    private static final String TIME_PROFILES = "model/time-profiles.yml";
    private static final String AFFINITY = "model/product-affinity.yml";
    private static final int VERSION_HEX_LENGTH = 12;

    @Bean
    ActiveModel activeModel(DataVersion dataVersion) {
        ModelDefinition definition = bind(PARAMS, "model", ModelDefinition.class);
        TimeProfileDefinition profiles = bind(TIME_PROFILES, "time-profiles", TimeProfileDefinition.class);
        AffinityDefinition affinity = bind(AFFINITY, "product-affinity", AffinityDefinition.class);
        return new ActiveModel(
                versionOf(dataVersion.value()),
                definition.scoring(),
                profiles.toProfiles(),
                new ProductAffinity(affinity.affinity()),
                definition.planner(),
                definition.vehicles());
    }

    private static <T> T bind(String location, String prefix, Class<T> type) {
        Binder binder = new Binder(ConfigurationPropertySources.from(load(location)));
        return binder.bind(prefix, type)
                .orElseThrow(() -> new IllegalStateException("Model file " + location + " is empty"));
    }

    private static List<PropertySource<?>> load(String location) {
        try {
            return new YamlPropertySourceLoader().load(location, new ClassPathResource(location));
        } catch (IOException exception) {
            throw new UncheckedIOException("Model file could not be read: " + location, exception);
        }
    }

    private static String versionOf(String dataVersion) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            for (String location : List.of(PARAMS, TIME_PROFILES, AFFINITY)) {
                digest.update(new ClassPathResource(location).getContentAsByteArray());
            }
            digest.update(dataVersion.getBytes(StandardCharsets.UTF_8));
            return "m-" + HexFormat.of().formatHex(digest.digest()).substring(0, VERSION_HEX_LENGTH);
        } catch (IOException exception) {
            throw new UncheckedIOException("Model files could not be hashed", exception);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is required by the Java platform", exception);
        }
    }
}
