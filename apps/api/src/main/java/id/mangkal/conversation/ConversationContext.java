package id.mangkal.conversation;

import java.time.OffsetDateTime;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

public record ConversationContext(
        @Nullable UUID reasonReportId,
        @Nullable OffsetDateTime reasonAskedAt,
        @Nullable Long pendingVisitCell) {

    public static final ConversationContext EMPTY = new ConversationContext(null, null, null);

    ConversationContext askedReason(UUID reportId, OffsetDateTime at) {
        return new ConversationContext(reportId, at, pendingVisitCell);
    }

    ConversationContext withPendingVisit(long cell) {
        return new ConversationContext(reasonReportId, reasonAskedAt, cell);
    }

    ConversationContext clearReason() {
        return new ConversationContext(null, null, pendingVisitCell);
    }

    ConversationContext clearVisit() {
        return new ConversationContext(reasonReportId, reasonAskedAt, null);
    }
}
