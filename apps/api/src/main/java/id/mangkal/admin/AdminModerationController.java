package id.mangkal.admin;

import id.mangkal.common.ApiException;
import id.mangkal.common.PageQuery;
import id.mangkal.common.PageView;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/moderation")
class AdminModerationController {

    @GetMapping
    PageView<ModerationItem> listModeration(@Valid @ParameterObject PageQuery page) {
        throw ApiException.notImplemented();
    }

    @PostMapping("/{id}/approve")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void approve(@PathVariable UUID id) {
        throw ApiException.notImplemented();
    }

    @PostMapping("/{id}/reject")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void reject(@PathVariable UUID id) {
        throw ApiException.notImplemented();
    }
}
