package id.mangkal.conversation;

import static org.assertj.core.api.Assertions.assertThat;

import id.mangkal.conversation.ConversationFlow.Outcome;
import id.mangkal.conversation.ConversationFlow.Step;
import org.junit.jupiter.api.Test;

class ConversationFlowTest {

    @Test
    void unknownNumberGetsRegistrationHelpAndStaysNew() {
        Step step = ConversationFlow.decide(ConversationState.NEW, new Command.Listen(), false);

        assertThat(step).isEqualTo(new Step(ConversationState.NEW, Outcome.REGISTRATION_HELP));
    }

    @Test
    void registeredVendorSayingHelloIsGreetedAndActivated() {
        Step step = ConversationFlow.decide(ConversationState.NEW, new Command.FreeText("halo"), true);

        assertThat(step).isEqualTo(new Step(ConversationState.ACTIVE, Outcome.GREET));
    }

    @Test
    void registeredVendorButtonIsHandledEvenWhenNew() {
        Step step = ConversationFlow.decide(ConversationState.NEW, new Command.Listen(), true);

        assertThat(step).isEqualTo(new Step(ConversationState.ACTIVE, Outcome.HANDLE));
    }
}
