package id.mangkal.admin;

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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/stop-points")
class AdminStopPointController {

    private final AdminStopPointService stops;

    AdminStopPointController(AdminStopPointService stops) {
        this.stops = stops;
    }

    @GetMapping
    PageView<StopPointView> listStopPoints(@Valid @ParameterObject PageQuery page) {
        return stops.list(Paging.size(page), Paging.offset(page));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    StopPointView createStopPoint(
            @AuthenticationPrincipal MangkalUser actor, @Valid @RequestBody StopPointRequest request) {
        return stops.create(actor.id(), request);
    }

    @PutMapping("/{id}")
    StopPointView updateStopPoint(
            @AuthenticationPrincipal MangkalUser actor,
            @PathVariable UUID id,
            @Valid @RequestBody StopPointRequest request) {
        return stops.update(actor.id(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteStopPoint(@AuthenticationPrincipal MangkalUser actor, @PathVariable UUID id) {
        stops.deactivate(actor.id(), id);
    }
}
