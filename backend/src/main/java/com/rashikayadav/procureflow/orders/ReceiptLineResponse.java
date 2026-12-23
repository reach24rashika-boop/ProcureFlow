package com.rashikayadav.procureflow.orders;
import java.util.UUID;
public record ReceiptLineResponse(UUID id,UUID purchaseOrderLineId,String sku,String productName,long acceptedQuantity,long rejectedQuantity){
 static ReceiptLineResponse from(ReceiptLine line){return new ReceiptLineResponse(line.getId(),line.getOrderLine().getId(),line.getOrderLine().getSku(),line.getOrderLine().getProductName(),line.getAcceptedQuantity(),line.getRejectedQuantity());}
}
