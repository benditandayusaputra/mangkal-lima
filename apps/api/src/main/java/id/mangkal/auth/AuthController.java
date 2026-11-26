package id.mangkal.auth;

import id.mangkal.common.ApiException;
import id.mangkal.common.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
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
@RequestMapping("/api/v1/auth")
class AuthController {

    private final AuthService auth;
    private final LoginLinkService links;
    private final PasskeyService passkeys;
    private final SessionSignIn sessions;

    AuthController(AuthService auth, LoginLinkService links, PasskeyService passkeys, SessionSignIn sessions) {
        this.auth = auth;
        this.links = links;
        this.passkeys = passkeys;
        this.sessions = sessions;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    SessionUser register(
            @Valid @RequestBody RegisterRequest request, HttpServletRequest http, HttpServletResponse response) {
        return signIn(auth.registerCompanion(request), http, response);
    }

    @PostMapping("/login")
    SessionUser login(@Valid @RequestBody LoginRequest request, HttpServletRequest http, HttpServletResponse response) {
        return signIn(auth.login(request), http, response);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void logout(HttpServletRequest http) {
        sessions.signOut(http);
    }

    @GetMapping("/me")
    SessionUser me(@AuthenticationPrincipal MangkalUser user) {
        return auth.sessionOf(user.id());
    }

    @PostMapping("/link/consume")
    SessionUser consumeLoginLink(
            @Valid @RequestBody LinkConsumeRequest request, HttpServletRequest http, HttpServletResponse response) {
        UUID userId = links.consume(request.token());
        MangkalUser user = auth.userById(userId);
        if (user.role() != Role.VENDOR) {
            throw new ApiException(ErrorCode.LINK_EXPIRED);
        }
        return signIn(user, http, response);
    }

    @GetMapping("/passkeys")
    List<PasskeyView> listPasskeys(@AuthenticationPrincipal MangkalUser user) {
        return passkeys.list(user.id());
    }

    @PatchMapping("/passkeys/{id}")
    PasskeyView renamePasskey(
            @AuthenticationPrincipal MangkalUser user,
            @PathVariable String id,
            @Valid @RequestBody PasskeyLabelRequest request) {
        return passkeys.rename(user.id(), id, request.label());
    }

    @DeleteMapping("/passkeys/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deletePasskey(@AuthenticationPrincipal MangkalUser user, @PathVariable String id, HttpServletRequest http) {
        passkeys.deleteOwn(user, id, http.getSession().getId());
    }

    private SessionUser signIn(MangkalUser user, HttpServletRequest http, HttpServletResponse response) {
        sessions.signIn(user, http, response);
        return auth.sessionOf(user.id());
    }
}
