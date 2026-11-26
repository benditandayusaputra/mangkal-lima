package id.mangkal.conversation;

import id.mangkal.conversation.VendorDirectory.Contact;
import id.mangkal.jobs.OutboxJob;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
class ScheduledConversations {

    private final ConversationService conversations;
    private final ConversationRepository repository;
    private final VendorDirectory vendors;

    ScheduledConversations(
            ConversationService conversations, ConversationRepository repository, VendorDirectory vendors) {
        this.conversations = conversations;
        this.repository = repository;
        this.vendors = vendors;
    }

    Optional<Target> targetFor(OutboxJob job, UUID vendorId) {
        Optional<Contact> contact = vendors.contact(vendorId);
        if (contact.isEmpty()) {
            return Optional.empty();
        }
        Optional<String> simSession = job.optional(OutboxJob.SIM_SESSION);
        if (simSession.isPresent()) {
            return repository
                    .find(ChannelKind.SIMULATOR, simSession.get())
                    .map(conversation -> new Target(conversation, contact.get().nickname()));
        }
        return contact.get()
                .whatsappNumber()
                .map(phone -> conversations.openFor(ChannelKind.WHATSAPP, phone, vendorId))
                .map(conversation -> new Target(conversation, contact.get().nickname()));
    }

    record Target(ConversationRef conversation, String nickname) {}
}
