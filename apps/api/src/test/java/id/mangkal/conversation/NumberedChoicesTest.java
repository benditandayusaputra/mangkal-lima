package id.mangkal.conversation;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class NumberedChoicesTest {

    private static final List<ChatButton> CHOICES = List.of(
            new ChatButton("REPORT:a:1", "Ramai"),
            new ChatButton("REPORT:a:0", "Biasa"),
            new ChatButton("REPORT:a:-1", "Sepi"));

    @Test
    void rendersChoicesAsNumberedLinesWithHint() {
        String rendered = NumberedChoices.render("Tadi bagaimana?", CHOICES, "Balas dengan angka pilihan.");

        assertThat(rendered).isEqualTo("Tadi bagaimana?\n\n1. Ramai\n2. Biasa\n3. Sepi\n\nBalas dengan angka pilihan.");
    }

    @Test
    void leavesTextUntouchedWithoutChoices() {
        assertThat(NumberedChoices.render("Halo", List.of(), "Balas dengan angka pilihan."))
                .isEqualTo("Halo");
    }

    @Test
    void resolvesNumberToButtonId() {
        assertThat(NumberedChoices.resolve(" 3 ", CHOICES)).contains("REPORT:a:-1");
        assertThat(NumberedChoices.resolve("1.", CHOICES)).contains("REPORT:a:1");
    }

    @Test
    void resolvesTitleIgnoringCase() {
        assertThat(NumberedChoices.resolve("biasa", CHOICES)).contains("REPORT:a:0");
    }

    @Test
    void ignoresNumbersOutsideTheChoicesAndOtherText() {
        assertThat(NumberedChoices.resolve("0", CHOICES)).isEmpty();
        assertThat(NumberedChoices.resolve("4", CHOICES)).isEmpty();
        assertThat(NumberedChoices.resolve("hujan deras", CHOICES)).isEmpty();
        assertThat(NumberedChoices.resolve("1", List.of())).isEmpty();
    }
}
