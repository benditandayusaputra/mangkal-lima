package id.mangkal.map;

import id.mangkal.scoring.PoiCategory;
import id.mangkal.scoring.ProductType;
import id.mangkal.scoring.Reason;
import java.util.List;
import java.util.Locale;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

@Component
public class ReasonText {

    private static final Locale INDONESIAN = Locale.forLanguageTag("id");

    private final MessageSource messages;

    ReasonText(MessageSource messages) {
        this.messages = messages;
    }

    public List<String> render(List<Reason> reasons, ProductType product) {
        return reasons.stream().map(reason -> render(reason, product)).toList();
    }

    public String productLabel(ProductType product) {
        return message("product." + product.name());
    }

    private String render(Reason reason, ProductType product) {
        PoiCategory category = reason.category();
        String categoryLabel = category == null ? "" : message("category." + category.name());
        String second = switch (reason.kind()) {
            case FEW_COMPETITORS -> productLabel(product);
            default -> categoryLabel;
        };
        return messages.getMessage("reason." + reason.kind().name(), new Object[] {reason.count(), second}, INDONESIAN);
    }

    private String message(String key) {
        return messages.getMessage(key, null, INDONESIAN);
    }
}
