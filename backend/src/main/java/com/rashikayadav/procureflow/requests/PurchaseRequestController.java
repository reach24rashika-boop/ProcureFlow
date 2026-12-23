package com.rashikayadav.procureflow.requests;

import com.rashikayadav.procureflow.common.PageEnvelope;
import com.rashikayadav.procureflow.common.Paging;
import com.rashikayadav.procureflow.identity.AppUserPrincipal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.Set;
import java.util.UUID;

@RestController @RequestMapping("/api/v1/purchase-requests")
public class PurchaseRequestController {
    private final PurchaseRequestService service;
    public PurchaseRequestController(PurchaseRequestService service) { this.service = service; }
    @GetMapping PageEnvelope<RequestResponse> list(@AuthenticationPrincipal AppUserPrincipal actor,
        @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size,
        @RequestParam(defaultValue="createdAt") String sort, @RequestParam(defaultValue="desc") String direction) {
        Pageable pageable = Paging.page(page, size, sort, direction, Set.of("createdAt", "updatedAt", "status"), "createdAt");
        return PageEnvelope.from(service.list(actor, pageable));
    }
    @PostMapping @PreAuthorize("hasAnyRole('REQUESTER','ADMIN')") RequestResponse create(@Valid @RequestBody RequestDraftInput input, @AuthenticationPrincipal AppUserPrincipal actor) { return service.create(input, actor); }
    @GetMapping("/{id}") RequestResponse get(@PathVariable UUID id, @AuthenticationPrincipal AppUserPrincipal actor) { return service.get(id, actor); }
    @PatchMapping("/{id}") RequestResponse update(@PathVariable UUID id, @Valid @RequestBody RequestDraftInput input, @AuthenticationPrincipal AppUserPrincipal actor) { return service.update(id, input, actor); }
    @PostMapping("/{id}/submit") @PreAuthorize("hasAnyRole('REQUESTER','ADMIN')") RequestResponse submit(@PathVariable UUID id, @RequestBody(required=false) SubmitInput input, @AuthenticationPrincipal AppUserPrincipal actor) { return service.submit(id, input == null ? null : input.version(), actor); }
    @PostMapping("/{id}/decision") @PreAuthorize("hasAnyRole('APPROVER','ADMIN')") RequestResponse decide(@PathVariable UUID id, @Valid @RequestBody DecisionInput input, @AuthenticationPrincipal AppUserPrincipal actor) { return service.decide(id, input, actor); }
    public record SubmitInput(@PositiveOrZero Long version) {}
}
