package id.mangkal.auth;

import java.util.UUID;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.webauthn.management.JdbcPublicKeyCredentialUserEntityRepository;
import org.springframework.security.web.webauthn.management.JdbcUserCredentialRepository;
import org.springframework.security.web.webauthn.management.PublicKeyCredentialUserEntityRepository;
import org.springframework.security.web.webauthn.management.UserCredentialRepository;

@Configuration(proxyBeanMethods = false)
class PasskeyConfig {

    @Bean
    PublicKeyCredentialUserEntityRepository userEntityRepository(JdbcOperations jdbc) {
        return new JdbcPublicKeyCredentialUserEntityRepository(jdbc);
    }

    @Bean
    UserCredentialRepository userCredentialRepository(JdbcOperations jdbc, PasskeyRegistrationListener listener) {
        return new ObservedCredentialRepository(new JdbcUserCredentialRepository(jdbc), listener);
    }

    @Bean
    UserDetailsService userDetailsService(AppUserRepository users) {
        return username -> users.findById(parse(username))
                .map(MangkalUser::new)
                .orElseThrow(() -> new UsernameNotFoundException("Unknown user"));
    }

    private static UUID parse(String username) {
        try {
            return UUID.fromString(username);
        } catch (IllegalArgumentException exception) {
            throw new UsernameNotFoundException("Unknown user", exception);
        }
    }
}
