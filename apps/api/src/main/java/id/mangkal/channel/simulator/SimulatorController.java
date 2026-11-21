package id.mangkal.channel.simulator;

import id.mangkal.auth.SessionUser;
import id.mangkal.common.ApiException;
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

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    SimSessionView createSession(@Valid @RequestBody SimSessionRequest request) {
        throw ApiException.notImplemented();
    }

    @PostMapping("/{id}/inputs")
    SimTurn sendInput(
            @PathVariable UUID id,
            @RequestHeader("X-Sim-Token") String simToken,
            @Valid @RequestBody SimInputRequest request) {
        throw ApiException.notImplemented();
    }

    @PostMapping("/{id}/clock")
    SimTurn advanceClock(
            @PathVariable UUID id,
            @RequestHeader("X-Sim-Token") String simToken,
            @Valid @RequestBody SimClockRequest request) {
        throw ApiException.notImplemented();
    }

    @GetMapping("/{id}")
    SimTranscript transcript(@PathVariable UUID id, @RequestHeader("X-Sim-Token") String simToken) {
        throw ApiException.notImplemented();
    }

    @PostMapping("/{id}/web-login")
    SessionUser webLogin(@PathVariable UUID id, @RequestHeader("X-Sim-Token") String simToken) {
        throw ApiException.notImplemented();
    }
}
