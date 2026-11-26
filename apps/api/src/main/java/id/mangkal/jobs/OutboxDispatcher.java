package id.mangkal.jobs;

import id.mangkal.common.Jakarta;
import java.time.Clock;
import java.time.Duration;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class OutboxDispatcher {

    private static final Logger LOG = LoggerFactory.getLogger(OutboxDispatcher.class);
    private static final int MAX_ATTEMPTS = 5;
    private static final Duration FIRST_BACKOFF = Duration.ofMinutes(1);

    private final Map<OutboxKind, OutboxHandler> handlers = new EnumMap<>(OutboxKind.class);
    private final OutboxQueue queue;
    private final Clock clock;

    OutboxDispatcher(List<OutboxHandler> handlers, OutboxQueue queue, Clock clock) {
        handlers.forEach(handler -> handler.kinds().forEach(kind -> this.handlers.put(kind, handler)));
        this.queue = queue;
        this.clock = clock;
    }

    public void dispatch(OutboxJob job) {
        OutboxHandler handler = handlers.get(job.kind());
        if (handler == null) {
            queue.fail(job, "No handler for " + job.kind());
            return;
        }
        try {
            queue.finish(job, handler.handle(job));
        } catch (RuntimeException exception) {
            LOG.warn("Outbox job {} ({}) failed on attempt {}", job.id(), job.kind(), job.attempts(), exception);
            reschedule(job, exception);
        }
    }

    private void reschedule(OutboxJob job, RuntimeException exception) {
        String error = exception.getClass().getSimpleName();
        if (job.attempts() >= MAX_ATTEMPTS) {
            queue.fail(job, error);
            return;
        }
        Duration backoff = FIRST_BACKOFF.multipliedBy(1L << (job.attempts() - 1));
        queue.retryOrFail(job, Jakarta.now(clock).plus(backoff), error);
    }
}
