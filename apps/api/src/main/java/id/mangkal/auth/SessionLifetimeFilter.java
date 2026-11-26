package id.mangkal.auth;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
class SessionLifetimeFilter extends OncePerRequestFilter {

    private final SessionLifetimes lifetimes;

    SessionLifetimeFilter(SessionLifetimes lifetimes) {
        this.lifetimes = lifetimes;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        chain.doFilter(request, response);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        HttpSession session = request.getSession(false);
        if (session == null || authentication == null || !(authentication.getPrincipal() instanceof MangkalUser user)) {
            return;
        }
        int lifetime = lifetimes.secondsFor(user.role());
        if (session.getMaxInactiveInterval() != lifetime) {
            session.setMaxInactiveInterval(lifetime);
        }
    }
}
