package id.mangkal.common;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
class TimeConfig {

    static final ZoneId JAKARTA = ZoneId.of("Asia/Jakarta");

    @Bean
    Clock clock() {
        return Clock.system(JAKARTA);
    }
}
