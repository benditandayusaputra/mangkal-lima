package id.mangkal.channel.simulator;

import id.mangkal.conversation.ChannelKind;
import id.mangkal.conversation.ConversationRef;
import id.mangkal.conversation.MessagingChannel;
import id.mangkal.conversation.OutgoingMessage;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
class SimulatorChannel implements MessagingChannel {

    @Override
    public ChannelKind kind() {
        return ChannelKind.SIMULATOR;
    }

    @Override
    public boolean isAvailable() {
        return true;
    }

    @Override
    public Optional<String> deliver(ConversationRef conversation, OutgoingMessage message) {
        return Optional.empty();
    }
}
