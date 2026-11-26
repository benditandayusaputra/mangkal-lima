package id.mangkal.auth;

import id.mangkal.common.ApiException;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

@Component
class PasswordPolicy {

    private static final String COMMON_PASSWORDS = "security/common-passwords.txt";

    private final Set<String> commonPasswords;

    PasswordPolicy() {
        try {
            String content = new ClassPathResource(COMMON_PASSWORDS).getContentAsString(StandardCharsets.UTF_8);
            this.commonPasswords = content.lines()
                    .map(line -> line.strip().toLowerCase(Locale.ROOT))
                    .filter(line -> !line.isEmpty())
                    .collect(Collectors.toUnmodifiableSet());
        } catch (IOException exception) {
            throw new UncheckedIOException("Common password list is missing", exception);
        }
    }

    void check(String password) {
        if (commonPasswords.contains(password.toLowerCase(Locale.ROOT))) {
            throw ApiException.invalid("password", "Kata sandi terlalu umum, pilih yang lain");
        }
    }
}
