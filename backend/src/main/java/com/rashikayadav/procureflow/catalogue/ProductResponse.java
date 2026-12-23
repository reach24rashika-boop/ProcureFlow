package com.rashikayadav.procureflow.catalogue;

import java.time.Instant;
import java.util.UUID;

public record ProductResponse(UUID id, String sku, String name, String description, String unit,
                              long reorderPoint, long onHand, boolean active, long version,
                              Instant createdAt, Instant updatedAt) {
    public static ProductResponse from(Product product) {
        return new ProductResponse(product.getId(), product.getSku(), product.getName(), product.getDescription(),
                product.getUnit(), product.getReorderPoint(), product.getOnHand(), product.isActive(),
                product.getVersion(), product.getCreatedAt(), product.getUpdatedAt());
    }
}
