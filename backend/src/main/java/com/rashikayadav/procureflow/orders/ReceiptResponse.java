package com.rashikayadav.procureflow.orders;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
public record ReceiptResponse(UUID id,UUID purchaseOrderId,String orderNumber,String idempotencyKey,String reference,List<ReceiptLineResponse> lines,Instant receivedAt){
 static ReceiptResponse from(Receipt r){return new ReceiptResponse(r.getId(),r.getOrder().getId(),r.getOrder().getOrderNumber(),r.getKey(),r.getReference(),r.getLines().stream().map(ReceiptLineResponse::from).toList(),r.getReceivedAt());}
}
