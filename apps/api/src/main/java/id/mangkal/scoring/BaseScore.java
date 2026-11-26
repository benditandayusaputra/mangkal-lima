package id.mangkal.scoring;

import java.util.List;

public record BaseScore(double demand, double competitors, List<CategoryContribution> topComponents) {

    public BaseScore {
        topComponents = List.copyOf(topComponents);
    }
}
