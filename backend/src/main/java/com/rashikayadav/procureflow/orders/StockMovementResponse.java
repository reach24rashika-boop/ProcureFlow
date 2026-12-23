package com.rashikayadav.procureflow.orders;
import java.time.Instant;
import java.util.UUID;
public record StockMovementResponse(UUID id,UUID productId,String sku,String productName,long delta,String sourceType,UUID sourceId,String actorEmail,Instant createdAt){static StockMovementResponse from(StockMovement m){return new StockMovementResponse(m.getId(),m.getProductId(),m.getSku(),m.getProductName(),m.getDelta(),m.getSourceType(),m.getSourceId(),m.getActorEmail(),m.getCreatedAt());}}
