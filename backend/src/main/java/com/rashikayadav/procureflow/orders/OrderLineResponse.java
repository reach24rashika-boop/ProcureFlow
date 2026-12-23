package com.rashikayadav.procureflow.orders;
import java.util.UUID;
public record OrderLineResponse(UUID id,String sku,String productName,String unit,long orderedQuantity,long receivedQuantity,long unitPriceMinor){
 static OrderLineResponse from(PurchaseOrderLine l,long received){return new OrderLineResponse(l.getId(),l.getSku(),l.getProductName(),l.getUnit(),l.getOrderedQuantity(),received,l.getUnitPriceMinor());}
}
