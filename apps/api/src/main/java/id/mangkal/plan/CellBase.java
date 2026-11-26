package id.mangkal.plan;

import id.mangkal.scoring.CategoryContribution;
import java.util.List;

record CellBase(double demand, double competitors, List<CategoryContribution> components) {

    static final CellBase EMPTY = new CellBase(0, 0, List.of());

    CellBase {
        components = List.copyOf(components);
    }
}
