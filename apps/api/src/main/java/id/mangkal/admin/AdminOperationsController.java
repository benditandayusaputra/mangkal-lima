package id.mangkal.admin;

import id.mangkal.auth.MangkalUser;
import id.mangkal.plan.ReplanRequest;
import id.mangkal.plan.ReplanResult;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin")
class AdminOperationsController {

    private final AdminOperationsService operations;

    AdminOperationsController(AdminOperationsService operations) {
        this.operations = operations;
    }

    @PostMapping("/replan")
    @ResponseStatus(HttpStatus.ACCEPTED)
    ReplanResult replan(@AuthenticationPrincipal MangkalUser actor, @Valid @RequestBody ReplanRequest request) {
        return operations.replan(actor.id(), request);
    }

    @GetMapping("/metrics")
    AdminMetrics metrics() {
        return operations.metrics();
    }
}
