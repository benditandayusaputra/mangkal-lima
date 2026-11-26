package id.mangkal.auth;

import java.time.Duration;
import org.springframework.stereotype.Component;

@Component
class SessionLifetimes {

    private static final Duration VENDOR = Duration.ofDays(30);
    private static final Duration STAFF = Duration.ofHours(8);

    int secondsFor(Role role) {
        return (int) (role == Role.VENDOR ? VENDOR : STAFF).toSeconds();
    }
}
