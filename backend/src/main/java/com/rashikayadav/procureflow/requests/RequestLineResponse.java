package com.rashikayadav.procureflow.requests;

import java.util.UUID;

public record RequestLineResponse(UUID id, UUID productId, String sku, String productName,
                                  long quantity, long estimatedUnitPriceMinor) {
    static RequestLineResponse from(PurchaseRequestLine line) { return new RequestLineResponse(line.getId(), line.getProduct().getId(), line.getProductSkuSnapshot(), line.getProductNameSnapshot(), line.getQuantity(), line.getEstimatedUnitPriceMinor()); }
}
