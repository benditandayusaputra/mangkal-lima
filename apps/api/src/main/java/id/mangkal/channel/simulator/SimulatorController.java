package id.mangkal.channel.simulator;

import id.mangkal.auth.SessionUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/sim/sessions")
class SimulatorController {

    private static final String TOKEN_HEADER = "X-Sim-Token";

    private final SimulatorService simulator;
    private final SimWebLogin webLogin;

    SimulatorController(SimulatorService simulator, SimWebLogin webLogin) {
        this.simulator = simulator;
        this.webLogin = webLogin;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    SimSessionView createSession(@Valid @RequestBody SimSessionRequest request) {
        return simulator.create(request.persona());
    }

    @PostMapping("/{id}/inputs")
    SimTurn sendInput(
            @PathVariable UUID id,
            @RequestHeader(TOKEN_HEADER) String simToken,
            @Valid @RequestBody SimInputRequest request) {
        return simulator.input(id, simToken, request);
    }

    @PostMapping("/{id}/clock")
    SimTurn advanceClock(
            @PathVariable UUID id,
            @RequestHeader(TOKEN_HEADER) String simToken,
            @Valid @RequestBody SimClockRequest request) {
        return simulator.advance(id, simToken, request.target());
    }

    @GetMapping("/{id}")
    SimTranscript transcript(@PathVariable UUID id, @RequestHeader(TOKEN_HEADER) String simToken) {
        return simulator.transcript(id, simToken);
    }

    @PostMapping("/{id}/web-login")
    SessionUser webLogin(
            @PathVariable UUID id,
            @RequestHeader(TOKEN_HEADER) String simToken,
            HttpServletRequest http,
            HttpServletResponse response) {
        return webLogin.signIn(simulator.vendorOf(id, simToken), http, response);
    }
}
