package id.mangkal.demo;

import id.mangkal.auth.AuthService;
import id.mangkal.auth.MangkalUser;
import id.mangkal.auth.SessionSignIn;
import id.mangkal.auth.SessionUser;
import id.mangkal.common.ApiException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth/demo")
class DemoLoginController {

    private final DemoLoginProperties properties;
    private final DemoAccountService demoAccounts;
    private final AuthService auth;
    private final SessionSignIn sessions;

    DemoLoginController(
            DemoLoginProperties properties, DemoAccountService demoAccounts, AuthService auth, SessionSignIn sessions) {
        this.properties = properties;
        this.demoAccounts = demoAccounts;
        this.auth = auth;
        this.sessions = sessions;
    }

    @GetMapping
    DemoAccountsView demoAccounts() {
        return new DemoAccountsView(properties.enabled() ? List.of(DemoAccount.values()) : List.of());
    }

    @PostMapping("/{account}")
    SessionUser signInAsDemo(@PathVariable DemoAccount account, HttpServletRequest http, HttpServletResponse response) {
        if (!properties.enabled()) {
            throw ApiException.notFound();
        }
        MangkalUser user = auth.userById(demoAccounts.userFor(account));
        sessions.signIn(user, http, response);
        return auth.sessionOf(user.id());
    }
}
