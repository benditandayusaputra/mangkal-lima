package id.mangkal.common;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import org.springframework.context.MessageSource;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class Problems {

    private static final String TYPE_BASE = "https://mangkal.id/errors/";
    private static final Locale INDONESIAN = Locale.forLanguageTag("id");

    private final MessageSource messages;
    private final JsonMapper jsonMapper;

    Problems(MessageSource messages, JsonMapper jsonMapper) {
        this.messages = messages;
        this.jsonMapper = jsonMapper;
    }

    public ProblemDetail create(ErrorCode code) {
        ProblemDetail problem = ProblemDetail.forStatus(code.status());
        problem.setType(URI.create(TYPE_BASE + code.slug()));
        problem.setTitle(titleOf(code));
        problem.setProperty("code", code.name());
        return problem;
    }

    public void write(HttpServletResponse response, ErrorCode code) throws IOException {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("type", TYPE_BASE + code.slug());
        body.put("title", titleOf(code));
        body.put("status", code.status().value());
        body.put("code", code.name());
        response.setStatus(code.status().value());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        jsonMapper.writeValue(response.getOutputStream(), body);
    }

    private String titleOf(ErrorCode code) {
        return String.valueOf(messages.getMessage("error." + code.name(), null, code.name(), INDONESIAN));
    }
}
