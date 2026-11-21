package id.mangkal.channel.simulator;

import jakarta.validation.constraints.NotNull;

public record SimSessionRequest(@NotNull SimPersona persona) {}
