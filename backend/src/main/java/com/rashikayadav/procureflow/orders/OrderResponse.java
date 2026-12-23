package com.rashikayadav.procureflow.orders;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
public record OrderResponse(UUID id,String orderNumber,UUID requestId,String vendorName,String vendorEmail,OrderStatus status,List<OrderLineResponse> lines,Instant createdAt,Instant sentAt,long version){
 static OrderResponse from(PurchaseOrder o,java.util.function.ToLongFunction<PurchaseOrderLine> received){return new OrderResponse(o.getId(),o.getOrderNumber(),o.getRequest().getId(),o.getVendor().getName(),o.getVendor().getEmail(),o.getStatus(),o.getLines().stream().map(l->OrderLineResponse.from(l,received.applyAsLong(l))).toList(),o.getCreatedAt(),o.getSentAt(),o.getVersion());}
}
