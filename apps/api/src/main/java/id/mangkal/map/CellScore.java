package id.mangkal.map;

import id.mangkal.scoring.CategoryContribution;
import java.util.List;

record CellScore(long cell, double demand, double competitors, List<CategoryContribution> components) {

    CellScore {
        components = List.copyOf(components);
    }

    static CellScore empty(long cell) {
        return new CellScore(cell, 0, 0, List.of());
    }
}
