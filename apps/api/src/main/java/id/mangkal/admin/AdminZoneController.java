package id.mangkal.admin;

import id.mangkal.common.ApiException;
import id.mangkal.common.ImportResult;
import id.mangkal.common.PageQuery;
import id.mangkal.common.PageView;
import id.mangkal.geo.ZoneStatus;
import id.mangkal.geo.ZoneType;
import jakarta.validation.Valid;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/admin/zones")
class AdminZoneController {

    @GetMapping
    PageView<AdminZoneView> listZones(
            @Valid @ParameterObject PageQuery page,
            @RequestParam(required = false) @Nullable ZoneType kind,
            @RequestParam(required = false) @Nullable ZoneStatus status) {
        throw ApiException.notImplemented();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    AdminZoneView createZone(@Valid @RequestBody ZoneRequest request) {
        throw ApiException.notImplemented();
    }

    @PatchMapping("/{id}")
    AdminZoneView updateZone(@PathVariable UUID id, @Valid @RequestBody ZoneUpdateRequest request) {
        throw ApiException.notImplemented();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteZone(@PathVariable UUID id) {
        throw ApiException.notImplemented();
    }

    @PostMapping(path = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ImportResult importZones(@RequestPart("file") MultipartFile file) {
        throw ApiException.notImplemented();
    }
}
