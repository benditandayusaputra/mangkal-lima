package id.mangkal.channel.simulator;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record SimTranscript(
        UUID id, SimPersona persona, OffsetDateTime simClock, boolean dayFinished, List<TranscriptEntry> entries) {}
