package com.rashikayadav.procureflow.orders;
import com.rashikayadav.procureflow.common.PageEnvelope;
import com.rashikayadav.procureflow.common.Paging;
import com.rashikayadav.procureflow.identity.AppUserPrincipal;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.Set;
import java.util.UUID;

@RestController @RequestMapping("/api/v1/purchase-orders")
@PreAuthorize("hasAnyRole('ADMIN','BUYER','RECEIVER')")
public class PurchaseOrderController{
 private final PurchaseOrderService service;
 public PurchaseOrderController(PurchaseOrderService service){this.service=service;}
 @GetMapping PageEnvelope<OrderResponse> list(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size,@RequestParam(defaultValue="createdAt") String sort,@RequestParam(defaultValue="desc") String direction){Pageable pageable=Paging.page(page,size,sort,direction,Set.of("createdAt","orderNumber","status"),"createdAt");return PageEnvelope.from(service.list(pageable));}
 @GetMapping("/{id}") OrderResponse get(@PathVariable UUID id){return service.get(id);}
 @PostMapping @PreAuthorize("hasAnyRole('ADMIN','BUYER')") OrderResponse create(@Valid @RequestBody CreateOrderInput input,@AuthenticationPrincipal AppUserPrincipal actor){return service.create(input,actor);}
 @PostMapping("/{id}/send") @PreAuthorize("hasAnyRole('ADMIN','BUYER')") OrderResponse send(@PathVariable UUID id){return service.send(id);}
 @PostMapping("/{id}/receipts") @PreAuthorize("hasAnyRole('ADMIN','RECEIVER')") ReceiptResponse receive(@PathVariable UUID id,@RequestHeader("Idempotency-Key") String key,@Valid @RequestBody ReceiptInput input,@AuthenticationPrincipal AppUserPrincipal actor){return service.receive(id,key,input,actor);}
}
