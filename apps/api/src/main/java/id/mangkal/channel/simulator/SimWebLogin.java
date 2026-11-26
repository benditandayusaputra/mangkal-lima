package id.mangkal.channel.simulator;

import id.mangkal.auth.AuthService;
import id.mangkal.auth.MangkalUser;
import id.mangkal.auth.SessionSignIn;
import id.mangkal.auth.SessionUser;
import id.mangkal.vendor.VendorService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
class SimWebLogin {

    private final VendorService vendors;
    private final AuthService auth;
    private final SessionSignIn sessions;

    SimWebLogin(VendorService vendors, AuthService auth, SessionSignIn sessions) {
        this.vendors = vendors;
        this.auth = auth;
        this.sessions = sessions;
    }

    SessionUser signIn(UUID vendorId, HttpServletRequest request, HttpServletResponse response) {
        MangkalUser user = auth.userById(vendors.userIdOf(vendorId));
        sessions.signIn(user, request, response);
        return auth.sessionOf(user.id());
    }
}
