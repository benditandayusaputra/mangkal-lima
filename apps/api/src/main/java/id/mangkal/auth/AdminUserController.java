package id.mangkal.auth;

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
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/users")
class AdminUserController {

    private final AdminUserService admins;
    private final PasskeyService passkeys;

    AdminUserController(AdminUserService admins, PasskeyService passkeys) {
        this.admins = admins;
        this.passkeys = passkeys;
    }

    @GetMapping
    PageView<AdminUserView> listAdminUsers(@Valid @ParameterObject PageQuery page) {
        return admins.list(Paging.page(page), Paging.size(page));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    AdminUserView createAdminUser(
            @AuthenticationPrincipal MangkalUser actor, @Valid @RequestBody AdminUserRequest request) {
        return admins.create(actor.id(), request);
    }

    @PatchMapping("/{id}")
    AdminUserView updateAdminUser(
            @AuthenticationPrincipal MangkalUser actor,
            @PathVariable UUID id,
            @Valid @RequestBody AdminUserUpdateRequest request) {
        return admins.update(actor.id(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteAdminUser(@AuthenticationPrincipal MangkalUser actor, @PathVariable UUID id) {
        admins.delete(actor.id(), id);
    }

    @DeleteMapping("/{id}/passkeys")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void resetAdminPasskeys(@AuthenticationPrincipal MangkalUser actor, @PathVariable UUID id) {
        admins.requireAdmin(id);
        passkeys.revokeAll(actor.id(), id);
    }
}
