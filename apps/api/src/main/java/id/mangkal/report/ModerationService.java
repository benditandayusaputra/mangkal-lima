package id.mangkal.report;

import id.mangkal.common.ApiException;
import id.mangkal.common.Jakarta;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ModerationService {

    private final ModerationRepository moderation;
    private final QualityRepository qualities;
    private final Clock clock;

    ModerationService(ModerationRepository moderation, QualityRepository qualities, Clock clock) {
        this.moderation = moderation;
        this.qualities = qualities;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<FlaggedReport> flagged(int limit, int offset) {
        return moderation.flagged(limit, offset);
    }

    @Transactional(readOnly = true)
    public long countFlagged() {
        return moderation.countFlagged();
    }

    @Transactional
    public void approve(UUID reportId) {
        resolve(reportId, true);
    }

    @Transactional
    public void reject(UUID reportId) {
        resolve(reportId, false);
    }

    private void resolve(UUID reportId, boolean isApproved) {
        QualityKey key = moderation.resolveFlag(reportId, isApproved).orElseThrow(ApiException::notFound);
        OffsetDateTime now = Jakarta.now(clock);
        qualities.recompute(key, now);
    }

    public record FlaggedReport(UUID id, String summary, double lat, double lng, OffsetDateTime createdAt) {}
}
