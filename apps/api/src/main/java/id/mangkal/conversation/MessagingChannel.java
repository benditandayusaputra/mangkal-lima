package id.mangkal.conversation;

import java.util.Optional;

public interface MessagingChannel {

    ChannelKind kind();

    boolean isAvailable();

    Optional<String> deliver(ConversationRef conversation, OutgoingMessage message);
}
