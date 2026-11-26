package id.mangkal.jobs;

import id.mangkal.common.Jakarta;
import java.time.Clock;
import java.time.Duration;
import java.time.OffsetDateTime;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
class OutboxWorker {

    private static final int BATCH = 20;
    private static final Duration LOCK = Duration.ofMinutes(5);

    private final OutboxQueue queue;
    private final OutboxDispatcher dispatcher;
    private final Clock clock;

    OutboxWorker(OutboxQueue queue, OutboxDispatcher dispatcher, Clock clock) {
        this.queue = queue;
        this.dispatcher = dispatcher;
        this.clock = clock;
    }

    @Scheduled(fixedDelayString = "PT15S", initialDelayString = "PT30S")
    void drain() {
        OffsetDateTime now = Jakarta.now(clock);
        queue.claimDue(now, now.plus(LOCK), BATCH).forEach(dispatcher::dispatch);
    }
}
