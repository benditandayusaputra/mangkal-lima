package id.mangkal.common;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CsrfFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy;
import org.springframework.security.web.header.writers.StaticHeadersWriter;

@Configuration(proxyBeanMethods = false)
class SecurityConfig {

    private static final String[] PUBLIC_AUTH_PATHS = {
        "/api/v1/auth/register",
        "/api/v1/auth/login",
        "/api/v1/auth/link/consume",
        "/api/v1/auth/demo",
        "/api/v1/auth/demo/*"
    };

    private static final int ARGON2_SALT_BYTES = 16;
    private static final int ARGON2_HASH_BYTES = 32;
    private static final int ARGON2_PARALLELISM = 1;
    private static final int ARGON2_MEMORY_KIB = 19_456;
    private static final int ARGON2_ITERATIONS = 2;
    private static final String WEBHOOK_PATH = "/webhooks/whatsapp";
    private static final String WAHA_WEBHOOK_PATH = "/webhooks/waha";
    private static final String RELYING_PARTY_NAME = "Mangkal";
    private static final String PERMISSIONS_POLICY = "geolocation=(self), camera=(), microphone=(), "
            + "publickey-credentials-create=(self), publickey-credentials-get=(self)";

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http, Problems problems, MangkalProperties properties, RateLimiter limiter) {
        return http.authorizeHttpRequests(SecurityConfig::authorize)
                .csrf(csrf -> csrf.spa().ignoringRequestMatchers(WEBHOOK_PATH, WAHA_WEBHOOK_PATH))
                .addFilterAfter(new CsrfCookieFilter(), CsrfFilter.class)
                .addFilterAfter(new RateLimitFilter(problems, limiter), CsrfCookieFilter.class)
                .exceptionHandling(errors -> errors.authenticationEntryPoint(
                                (request, response, exception) -> problems.write(response, ErrorCode.UNAUTHENTICATED))
                        .accessDeniedHandler(
                                (request, response, exception) -> problems.write(response, ErrorCode.FORBIDDEN)))
                .headers(headers -> securityHeaders(headers, properties.tileOrigin()))
                .webAuthn(passkeys -> passkeys.rpName(RELYING_PARTY_NAME)
                        .rpId(properties.passkeyRelyingPartyId())
                        .allowedOrigins(properties.passkeyOrigins())
                        .disableDefaultRegistrationPage(true))
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .requestCache(cache -> cache.disable())
                .sessionManagement(Customizer.withDefaults())
                .build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new Argon2PasswordEncoder(
                ARGON2_SALT_BYTES, ARGON2_HASH_BYTES, ARGON2_PARALLELISM, ARGON2_MEMORY_KIB, ARGON2_ITERATIONS);
    }

    private static void authorize(
            AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry rules) {
        rules.requestMatchers(PUBLIC_AUTH_PATHS)
                .permitAll()
                .requestMatchers("/webauthn/authenticate/options", "/login/webauthn")
                .permitAll()
                .requestMatchers("/webauthn/**")
                .authenticated()
                .requestMatchers("/api/v1/auth/**")
                .authenticated()
                .requestMatchers("/api/v1/me/**")
                .hasRole("VENDOR")
                .requestMatchers("/api/v1/companion/**")
                .hasRole("COMPANION")
                .requestMatchers("/api/v1/admin/users/**")
                .hasRole("SUPERADMIN")
                .requestMatchers("/api/v1/admin/**")
                .hasAnyRole("ADMIN", "SUPERADMIN")
                .requestMatchers("/api/v1/map/meta", "/api/v1/sim/**", "/api/v1/openapi.json")
                .permitAll()
                .requestMatchers("/api/v1/map/**")
                .authenticated()
                .requestMatchers(WEBHOOK_PATH, WAHA_WEBHOOK_PATH, "/media/**", "/actuator/health")
                .permitAll()
                .requestMatchers("/api/**", "/actuator/**", "/webhooks/**")
                .denyAll()
                .anyRequest()
                .permitAll();
    }

    private static void securityHeaders(HeadersConfigurer<HttpSecurity> headers, String tileOrigin) {
        String policy = ("default-src 'self'; script-src 'self'; style-src 'self' 'unsafe-inline'; "
                        + "img-src 'self' data: %1$s; connect-src 'self' %1$s; object-src 'none'; "
                        + "base-uri 'self'; form-action 'self'; frame-ancestors 'none'")
                .formatted(tileOrigin);
        headers.contentSecurityPolicy(csp -> csp.policyDirectives(policy))
                .referrerPolicy(referrer -> referrer.policy(ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
                .addHeaderWriter(new StaticHeadersWriter("Permissions-Policy", PERMISSIONS_POLICY));
    }
}
