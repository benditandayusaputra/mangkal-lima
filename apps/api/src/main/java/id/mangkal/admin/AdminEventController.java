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
@RequestMapping("/api/v1/admin/events")
class AdminEventController {

    private final AdminEventService events;

    AdminEventController(AdminEventService events) {
        this.events = events;
    }

    @GetMapping
    PageView<EventView> listEvents(@Valid @ParameterObject PageQuery page) {
        return events.list(Paging.size(page), Paging.offset(page));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    EventView createEvent(@AuthenticationPrincipal MangkalUser actor, @Valid @RequestBody EventRequest request) {
        return events.create(actor.id(), request);
    }

    @PutMapping("/{id}")
    EventView updateEvent(
            @AuthenticationPrincipal MangkalUser actor,
            @PathVariable UUID id,
            @Valid @RequestBody EventRequest request) {
        return events.update(actor.id(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteEvent(@AuthenticationPrincipal MangkalUser actor, @PathVariable UUID id) {
        events.delete(actor.id(), id);
    }
}
