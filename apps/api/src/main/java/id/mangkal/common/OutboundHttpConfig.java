package id.mangkal.common;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration(proxyBeanMethods = false)
class OutboundHttpConfig {

    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(5);
    private static final Duration READ_TIMEOUT = Duration.ofSeconds(10);
    private static final List<String> FIXED_HOSTS = List.of(
            "graph.facebook.com",
            "api.open-meteo.com",
            "texttospeech.googleapis.com",
            "speech.googleapis.com",
            "oauth2.googleapis.com",
            "maps.app.goo.gl",
            "goo.gl");

    @Bean
    RestClient outboundRestClient(@Value("${mangkal.llm.base-url:}") String llmBaseUrl) {
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(CONNECT_TIMEOUT)
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(client);
        factory.setReadTimeout(READ_TIMEOUT);
        return RestClient.builder()
                .requestFactory(factory)
                .requestInterceptor(new AllowedHosts(allowedHosts(llmBaseUrl)))
                .build();
    }

    private static Set<String> allowedHosts(String llmBaseUrl) {
        Set<String> hosts = new HashSet<>(FIXED_HOSTS);
        if (!llmBaseUrl.isBlank()) {
            hosts.add(URI.create(llmBaseUrl).getHost().toLowerCase(Locale.ROOT));
        }
        return Set.copyOf(hosts);
    }

    private record AllowedHosts(Set<String> hosts) implements ClientHttpRequestInterceptor {

        @Override
        public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution)
                throws IOException {
            String host = String.valueOf(request.getURI().getHost()).toLowerCase(Locale.ROOT);
            if (!"https".equals(request.getURI().getScheme()) || !hosts.contains(host)) {
                throw new IOException("Outbound host is not allowed: " + host);
            }
            return execution.execute(request, body);
        }
    }
}
