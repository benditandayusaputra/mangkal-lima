package id.mangkal.auth;

import id.mangkal.common.ApiException;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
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
@RequestMapping("/api/v1/auth")
class AuthController {

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    SessionUser register(@Valid @RequestBody RegisterRequest request) {
        throw ApiException.notImplemented();
    }

    @PostMapping("/login")
    SessionUser login(@Valid @RequestBody LoginRequest request) {
        throw ApiException.notImplemented();
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void logout() {
        throw ApiException.notImplemented();
    }

    @GetMapping("/me")
    SessionUser me() {
        throw ApiException.notImplemented();
    }

    @PostMapping("/link/consume")
    SessionUser consumeLoginLink(@Valid @RequestBody LinkConsumeRequest request) {
        throw ApiException.notImplemented();
    }

    @GetMapping("/passkeys")
    List<PasskeyView> listPasskeys() {
        throw ApiException.notImplemented();
    }

    @PatchMapping("/passkeys/{id}")
    PasskeyView renamePasskey(@PathVariable String id, @Valid @RequestBody PasskeyLabelRequest request) {
        throw ApiException.notImplemented();
    }

    @DeleteMapping("/passkeys/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deletePasskey(@PathVariable String id) {
        throw ApiException.notImplemented();
    }
}
