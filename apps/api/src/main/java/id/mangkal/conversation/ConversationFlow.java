package id.mangkal.conversation;

final class ConversationFlow {

    private ConversationFlow() {}

    static Step decide(ConversationState state, Command command, boolean isKnownVendor) {
        if (!isKnownVendor) {
            return new Step(state, Outcome.REGISTRATION_HELP);
        }
        if (state == ConversationState.NEW && command.isSmallTalk()) {
            return new Step(ConversationState.ACTIVE, Outcome.GREET);
        }
        return new Step(ConversationState.ACTIVE, Outcome.HANDLE);
    }

    enum Outcome {
        GREET,
        REGISTRATION_HELP,
        HANDLE
    }

    record Step(ConversationState next, Outcome outcome) {}
}
