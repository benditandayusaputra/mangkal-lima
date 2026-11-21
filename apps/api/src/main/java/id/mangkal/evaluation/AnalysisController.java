package id.mangkal.evaluation;

import id.mangkal.common.ApiException;
import id.mangkal.common.PageQuery;
import id.mangkal.common.PageView;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/analysis")
class AnalysisController {

    @GetMapping
    AnalysisView analysis(@Valid @ParameterObject AnalysisQuery query) {
        throw ApiException.notImplemented();
    }

    @GetMapping("/reports")
    PageView<AnalysisReportView> listAnalysisReports(@Valid @ParameterObject PageQuery page) {
        throw ApiException.notImplemented();
    }

    @GetMapping(path = "/reports/{id}.csv", produces = "text/csv")
    String analysisReportCsv(@PathVariable UUID id) {
        throw ApiException.notImplemented();
    }

    @PostMapping("/run")
    @ResponseStatus(HttpStatus.CREATED)
    AnalysisReportView runAnalysis(@Valid @RequestBody AnalysisRunRequest request) {
        throw ApiException.notImplemented();
    }

    @GetMapping("/actions")
    PageView<AnalysisActionView> listAnalysisActions(@Valid @ParameterObject PageQuery page) {
        throw ApiException.notImplemented();
    }

    @PostMapping("/actions")
    @ResponseStatus(HttpStatus.CREATED)
    AnalysisActionView createAnalysisAction(@Valid @RequestBody AnalysisActionRequest request) {
        throw ApiException.notImplemented();
    }

    @DeleteMapping("/actions/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void revokeAnalysisAction(@PathVariable UUID id) {
        throw ApiException.notImplemented();
    }
}
