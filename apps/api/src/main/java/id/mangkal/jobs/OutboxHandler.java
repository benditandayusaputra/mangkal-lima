package id.mangkal.jobs;

import java.util.Set;

public interface OutboxHandler {

    Set<OutboxKind> kinds();

    OutboxOutcome handle(OutboxJob job);
}
