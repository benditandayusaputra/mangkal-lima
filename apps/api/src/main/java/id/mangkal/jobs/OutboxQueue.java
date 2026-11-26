package id.mangkal.jobs;

import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OutboxQueue {

    private final OutboxRepository repository;

    OutboxQueue(OutboxRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void enqueue(NewOutboxJob job) {
        repository.insert(job);
    }

    @Transactional
    public void enqueueAll(List<NewOutboxJob> jobs) {
        jobs.forEach(repository::insert);
    }

    @Transactional
    public int cancelPending(String payloadKey, String payloadValue) {
        return repository.cancelPending(payloadKey, payloadValue);
    }

    @Transactional
    public List<OutboxJob> claimSimulated(String simSessionId, OffsetDateTime until) {
        return repository.claimSimulated(simSessionId, until);
    }

    @Transactional
    List<OutboxJob> claimDue(OffsetDateTime now, OffsetDateTime lockedUntil, int limit) {
        repository.releaseExpiredLocks(now);
        return repository.claimDue(now, lockedUntil, limit);
    }

    @Transactional
    void finish(OutboxJob job, OutboxOutcome outcome) {
        repository.finish(job.id(), outcome);
    }

    @Transactional
    void retryOrFail(OutboxJob job, OffsetDateTime retryAt, String error) {
        repository.retryOrFail(job.id(), retryAt, error);
    }

    @Transactional
    void fail(OutboxJob job, String error) {
        repository.retryOrFail(job.id(), null, error);
    }
}
