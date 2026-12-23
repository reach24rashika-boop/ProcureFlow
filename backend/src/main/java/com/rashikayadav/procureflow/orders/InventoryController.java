package com.rashikayadav.procureflow.orders;
import com.rashikayadav.procureflow.common.PageEnvelope;
import com.rashikayadav.procureflow.common.Paging;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.Set;
@RestController @RequestMapping("/api/v1/inventory/movements") @PreAuthorize("hasAnyRole('ADMIN','BUYER','RECEIVER','REQUESTER','APPROVER')")
public class InventoryController{
 private final PurchaseOrderService service;
 public InventoryController(PurchaseOrderService service){this.service=service;}
 @GetMapping PageEnvelope<StockMovementResponse> list(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size){Pageable pageable=Paging.page(page,size,"createdAt","desc",Set.of("createdAt"),"createdAt");return PageEnvelope.from(service.stockMovements(pageable));}
}
