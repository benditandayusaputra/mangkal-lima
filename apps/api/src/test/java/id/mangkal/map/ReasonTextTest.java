package id.mangkal.map;

import static org.assertj.core.api.Assertions.assertThat;

import id.mangkal.scoring.ProductType;
import id.mangkal.scoring.Reason;
import id.mangkal.scoring.ReasonKind;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.ResourceBundleMessageSource;

class ReasonTextTest {

    private final ReasonText text = new ReasonText(messages());

    @Test
    void zeroCompetitorsReadsNaturally() {
        assertThat(text.render(List.of(new Reason(ReasonKind.FEW_COMPETITORS, 0, null)), ProductType.KOPI))
                .containsExactly("tidak ada pedagang kopi lain di sekitar");
        assertThat(text.render(List.of(new Reason(ReasonKind.FEW_COMPETITORS, 2, null)), ProductType.KOPI))
                .containsExactly("hanya 2 pedagang kopi lain di sekitar");
    }

    private static ResourceBundleMessageSource messages() {
        ResourceBundleMessageSource source = new ResourceBundleMessageSource();
        source.setBasename("messages/id");
        source.setDefaultEncoding(StandardCharsets.UTF_8.name());
        return source;
    }
}
