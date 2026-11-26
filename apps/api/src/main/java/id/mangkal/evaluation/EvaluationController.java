package id.mangkal.evaluation;

import id.mangkal.common.ApiException;
import id.mangkal.common.ImportResult;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/admin/evaluation")
class EvaluationController {

    private static final long MAX_UPLOAD_BYTES = 2L * 1024 * 1024;

    private final EvaluationService evaluation;

    EvaluationController(EvaluationService evaluation) {
        this.evaluation = evaluation;
    }

    @PostMapping(path = "/interviews", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ImportResult importInterviews(@RequestPart("file") MultipartFile file) {
        if (file.isEmpty() || file.getSize() > MAX_UPLOAD_BYTES) {
            throw ApiException.invalid("file", "Berkas CSV wajib ada dan maksimal 2 MB");
        }
        try (Reader reader = new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8)) {
            return evaluation.importInterviews(reader);
        } catch (IOException exception) {
            throw new UncheckedIOException("Uploaded CSV could not be read", exception);
        }
    }

    @PostMapping("/run")
    @ResponseStatus(HttpStatus.CREATED)
    EvalRunView runEvaluation() {
        return evaluation.run();
    }
}
