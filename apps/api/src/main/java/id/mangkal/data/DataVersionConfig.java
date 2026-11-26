package id.mangkal.data;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.HexFormat;
import java.util.List;
import java.util.stream.Stream;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
class DataVersionConfig {

    private static final int HASH_HEX_LENGTH = 10;

    @Bean
    DataVersion dataVersion(SeedProperties properties) {
        Path directory = Path.of(properties.directory());
        if (!Files.isDirectory(directory)) {
            return new DataVersion(DataVersion.NONE);
        }
        return new DataVersion(hashOf(directory));
    }

    private static String hashOf(Path directory) {
        try (Stream<Path> files = Files.list(directory)) {
            List<Path> csvFiles = files.filter(file -> file.toString().endsWith(".csv"))
                    .sorted()
                    .toList();
            if (csvFiles.isEmpty()) {
                return DataVersion.NONE;
            }
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            LocalDate newest = LocalDate.EPOCH;
            for (Path file : csvFiles) {
                digest.update(Files.readAllBytes(file));
                LocalDate modified =
                        LocalDate.ofInstant(Files.getLastModifiedTime(file).toInstant(), ZoneOffset.UTC);
                newest = modified.isAfter(newest) ? modified : newest;
            }
            return newest + "." + HexFormat.of().formatHex(digest.digest()).substring(0, HASH_HEX_LENGTH);
        } catch (IOException exception) {
            throw new UncheckedIOException("Seed directory could not be read", exception);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is required by the Java platform", exception);
        }
    }
}
