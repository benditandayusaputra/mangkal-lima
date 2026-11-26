package id.mangkal.conversation;

import id.mangkal.report.ReportSource;
import java.time.OffsetDateTime;
import java.util.UUID;

record Turn(ConversationRef conversation, UUID vendorId, String nickname, Command command, OffsetDateTime now) {

    ReportSource source() {
        return conversation.channel() == ChannelKind.WHATSAPP ? ReportSource.WHATSAPP : ReportSource.SIMULATOR;
    }

    ConversationContext context() {
        return conversation.context();
    }
}
