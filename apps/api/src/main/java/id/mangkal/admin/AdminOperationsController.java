package id.mangkal.admin;

import id.mangkal.common.ApiException;
import id.mangkal.plan.ReplanRequest;
import id.mangkal.plan.ReplanResult;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin")
class AdminOperationsController {

    @PostMapping("/replan")
    @ResponseStatus(HttpStatus.ACCEPTED)
    ReplanResult replan(@Valid @RequestBody ReplanRequest request) {
        throw ApiException.notImplemented();
    }

    @GetMapping("/metrics")
    AdminMetrics metrics() {
        throw ApiException.notImplemented();
    }
}
