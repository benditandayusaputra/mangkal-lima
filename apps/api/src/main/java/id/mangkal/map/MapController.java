package id.mangkal.map;

import id.mangkal.common.ApiException;
import id.mangkal.common.Patterns;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import java.util.List;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/map")
class MapController {

    @GetMapping("/meta")
    MapMeta meta() {
        throw ApiException.notImplemented();
    }

    @GetMapping("/heat")
    HeatMapView heat(@Valid @ParameterObject HeatQuery query) {
        throw ApiException.notImplemented();
    }

    @GetMapping("/cells/{cell}")
    CellExplanation cell(
            @PathVariable @Pattern(regexp = Patterns.H3_CELL) String cell, @Valid @ParameterObject HeatQuery query) {
        throw ApiException.notImplemented();
    }

    @GetMapping("/zones")
    List<ZoneView> zones(@RequestParam @Pattern(regexp = Patterns.BBOX) String bbox) {
        throw ApiException.notImplemented();
    }
}
