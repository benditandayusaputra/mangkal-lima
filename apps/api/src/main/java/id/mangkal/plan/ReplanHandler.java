package id.mangkal.plan;

import id.mangkal.jobs.OutboxHandler;
import id.mangkal.jobs.OutboxJob;
import id.mangkal.jobs.OutboxKeys;
import id.mangkal.jobs.OutboxKind;
import id.mangkal.jobs.OutboxOutcome;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
class ReplanHandler implements OutboxHandler {

    private final ReplanService replans;

    ReplanHandler(ReplanService replans) {
        this.replans = replans;
    }

    @Override
    public Set<OutboxKind> kinds() {
        return Set.of(OutboxKind.REPLAN);
    }

    @Override
    public OutboxOutcome handle(OutboxJob job) {
        PlanChange change =
                job.optional(OutboxKeys.REASON).map(PlanChange::valueOf).orElse(PlanChange.ADMIN);
        return replans.replan(job.uuid(OutboxKeys.VENDOR), change).isPresent()
                ? OutboxOutcome.DONE
                : OutboxOutcome.SKIPPED;
    }
}
