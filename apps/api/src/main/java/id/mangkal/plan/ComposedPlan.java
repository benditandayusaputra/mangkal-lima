package id.mangkal.plan;

import java.util.List;

record ComposedPlan(List<ComposedStop> main, List<ComposedStop> backup) {

    static final ComposedPlan INFEASIBLE = new ComposedPlan(List.of(), List.of());

    ComposedPlan {
        main = List.copyOf(main);
        backup = List.copyOf(backup);
    }

    boolean isFeasible() {
        return !main.isEmpty();
    }
}
