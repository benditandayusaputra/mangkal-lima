package id.mangkal.channel.simulator;

import jakarta.validation.constraints.NotNull;

public record SimClockRequest(@NotNull SimClockTarget target) {}
