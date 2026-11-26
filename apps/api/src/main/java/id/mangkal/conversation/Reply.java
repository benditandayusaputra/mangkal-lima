package id.mangkal.conversation;

import java.util.List;

record Reply(List<OutgoingMessage> messages, ConversationContext context) {

    Reply {
        messages = List.copyOf(messages);
    }

    static Reply of(ConversationContext context, OutgoingMessage... messages) {
        return new Reply(List.of(messages), context);
    }
}
