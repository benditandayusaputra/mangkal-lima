package id.mangkal.evaluation;

import id.mangkal.auth.MangkalUser;
import id.mangkal.common.PageQuery;
import id.mangkal.common.PageView;
import id.mangkal.common.Paging;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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

    private final AnalysisService analysis;
    private final AnalysisActionService actions;

    AnalysisController(AnalysisService analysis, AnalysisActionService actions) {
        this.analysis = analysis;
        this.actions = actions;
    }

    @GetMapping
    AnalysisView analysis(@Valid @ParameterObject AnalysisQuery query) {
        return analysis.analyze(query);
    }

    @GetMapping("/reports")
    PageView<AnalysisReportView> listAnalysisReports(@Valid @ParameterObject PageQuery page) {
        return analysis.reports(Paging.size(page), Paging.offset(page));
    }

    @GetMapping(path = "/reports/{id}.csv", produces = "text/csv")
    String analysisReportCsv(@PathVariable UUID id) {
        return analysis.csv(id);
    }

    @PostMapping("/run")
    @ResponseStatus(HttpStatus.CREATED)
    AnalysisReportView runAnalysis(@Valid @RequestBody AnalysisRunRequest request) {
        return analysis.snapshot(request);
    }

    @GetMapping("/actions")
    PageView<AnalysisActionView> listAnalysisActions(@Valid @ParameterObject PageQuery page) {
        return actions.list(Paging.size(page), Paging.offset(page));
    }

    @PostMapping("/actions")
    @ResponseStatus(HttpStatus.CREATED)
    AnalysisActionView createAnalysisAction(
            @AuthenticationPrincipal MangkalUser actor, @Valid @RequestBody AnalysisActionRequest request) {
        return actions.create(actor.id(), request);
    }

    @DeleteMapping("/actions/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void revokeAnalysisAction(@AuthenticationPrincipal MangkalUser actor, @PathVariable UUID id) {
        actions.revoke(actor.id(), id);
    }
}
