package com.rashikayadav.procureflow.orders;
import com.rashikayadav.procureflow.catalogue.Product;
import com.rashikayadav.procureflow.identity.AppUser;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="stock_movements")
public class StockMovement{
 @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="product_id",nullable=false) private Product product;
 @Column(nullable=false) private long delta;
 @Column(name="source_type",nullable=false,length=24,updatable=false) private String sourceType;
 @Column(name="source_id",nullable=false,updatable=false) private UUID sourceId;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="actor_id",nullable=false,updatable=false) private AppUser actor;
 @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt=Instant.now();
 protected StockMovement(){}
 public StockMovement(Product product,long delta,UUID receiptId,AppUser actor){this.product=product;this.delta=delta;this.sourceType="RECEIPT";this.sourceId=receiptId;this.actor=actor;}
 public UUID getId(){return id;} public UUID getProductId(){return product.getId();} public String getSku(){return product.getSku();} public String getProductName(){return product.getName();} public long getDelta(){return delta;} public String getSourceType(){return sourceType;} public UUID getSourceId(){return sourceId;} public String getActorEmail(){return actor.getEmail();} public Instant getCreatedAt(){return createdAt;}
}
