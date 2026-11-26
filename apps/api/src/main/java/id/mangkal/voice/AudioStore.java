package id.mangkal.voice;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
class AudioStore {

    private final Path directory;

    AudioStore(MediaProperties properties) {
        this.directory =
                Path.of(properties.directory(), "audio").toAbsolutePath().normalize();
    }

    String write(UUID id, byte[] audio) {
        try {
            Files.createDirectories(directory);
            Path file = directory.resolve(id + ".ogg");
            Files.write(file, audio);
            return file.getFileName().toString();
        } catch (IOException exception) {
            throw new UncheckedIOException("Audio could not be stored", exception);
        }
    }

    byte[] read(String name) {
        try {
            return Files.readAllBytes(resolve(name));
        } catch (IOException exception) {
            throw new UncheckedIOException("Audio could not be read", exception);
        }
    }

    void delete(String name) {
        try {
            Files.deleteIfExists(resolve(name));
        } catch (IOException exception) {
            throw new UncheckedIOException("Audio could not be deleted", exception);
        }
    }

    private Path resolve(String name) {
        Path file = directory.resolve(name).normalize();
        if (!file.startsWith(directory)) {
            throw new IllegalArgumentException("Audio path escapes the media directory");
        }
        return file;
    }
}
