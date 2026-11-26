package id.mangkal.admin;

import id.mangkal.auth.MangkalUser;
import id.mangkal.common.Ids;
import id.mangkal.common.PageQuery;
import id.mangkal.common.PageView;
import id.mangkal.common.Paging;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/partners")
class AdminPartnerController {

    private final AdminStopPointService stops;

    AdminPartnerController(AdminStopPointService stops) {
        this.stops = stops;
    }

    @GetMapping
    PageView<PartnerView> listPartners(@Valid @ParameterObject PageQuery page) {
        return stops.partners(Paging.size(page), Paging.offset(page));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    PartnerView createPartner(@AuthenticationPrincipal MangkalUser actor, @Valid @RequestBody PartnerRequest request) {
        return stops.savePartner(actor.id(), Ids.newId(), request);
    }

    @PutMapping("/{id}")
    PartnerView updatePartner(
            @AuthenticationPrincipal MangkalUser actor,
            @PathVariable UUID id,
            @Valid @RequestBody PartnerRequest request) {
        return stops.updatePartner(actor.id(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deletePartner(@AuthenticationPrincipal MangkalUser actor, @PathVariable UUID id) {
        stops.deletePartner(actor.id(), id);
    }
}
