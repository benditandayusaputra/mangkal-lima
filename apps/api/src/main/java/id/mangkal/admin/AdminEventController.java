package id.mangkal.admin;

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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/events")
class AdminEventController {

    @GetMapping
    PageView<EventView> listEvents(@Valid @ParameterObject PageQuery page) {
        throw ApiException.notImplemented();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    EventView createEvent(@Valid @RequestBody EventRequest request) {
        throw ApiException.notImplemented();
    }

    @PutMapping("/{id}")
    EventView updateEvent(@PathVariable UUID id, @Valid @RequestBody EventRequest request) {
        throw ApiException.notImplemented();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteEvent(@PathVariable UUID id) {
        throw ApiException.notImplemented();
    }
}
