package id.mangkal.map;

import id.mangkal.common.Patterns;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/map")
class MapController {

    private final MapService map;

    MapController(MapService map) {
        this.map = map;
    }

    @GetMapping("/meta")
    MapMeta meta() {
        return map.meta();
    }

    @GetMapping("/heat")
    HeatMapView heat(@Valid @ParameterObject HeatQuery query) {
        return map.heat(query);
    }

    @GetMapping("/cells/{cell}")
    CellExplanation cell(
            @PathVariable @Pattern(regexp = Patterns.H3_CELL) String cell, @Valid @ParameterObject HeatQuery query) {
        return map.explain(cell, query);
    }
}
