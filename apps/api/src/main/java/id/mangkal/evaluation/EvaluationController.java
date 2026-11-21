package id.mangkal.evaluation;

import id.mangkal.common.ApiException;
import id.mangkal.common.ImportResult;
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

    @PostMapping(path = "/interviews", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ImportResult importInterviews(@RequestPart("file") MultipartFile file) {
        throw ApiException.notImplemented();
    }

    @PostMapping("/run")
    @ResponseStatus(HttpStatus.CREATED)
    EvalRunView runEvaluation() {
        throw ApiException.notImplemented();
    }
}
