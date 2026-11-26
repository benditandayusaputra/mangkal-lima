package id.mangkal.admin;

import id.mangkal.auth.MangkalUser;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/jobs")
class AdminJobController {

    private final AdminJobService jobs;

    AdminJobController(AdminJobService jobs) {
        this.jobs = jobs;
    }

    @PostMapping("/{job}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    JobStatusView runJob(@AuthenticationPrincipal MangkalUser actor, @PathVariable AdminJob job) {
        return jobs.start(actor.id(), job);
    }
}
