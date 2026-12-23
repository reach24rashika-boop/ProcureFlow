package com.rashikayadav.procureflow.catalogue;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "products")
public class Product {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false, length = 64)
    private String sku;
    @Column(nullable = false, length = 120)
    private String name;
    @Column(length = 1000)
    private String description;
    @Column(nullable = false, length = 24)
    private String unit;
    @Column(name = "reorder_point", nullable = false)
    private long reorderPoint;
    @Column(name = "on_hand", nullable = false)
    private long onHand;
    @Column(nullable = false)
    private boolean active = true;
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
    @Version
    private long version;

    protected Product() {}

    public Product(String sku, String name, String description, String unit, long reorderPoint) {
        this.sku = sku;
        this.name = name;
        this.description = description;
        this.unit = unit;
        this.reorderPoint = reorderPoint;
        this.onHand = 0;
        this.active = true;
    }

    @PrePersist
    void beforeInsert() { createdAt = updatedAt = Instant.now(); }
    @PreUpdate
    void beforeUpdate() { updatedAt = Instant.now(); }

    public UUID getId() { return id; }
    public String getSku() { return sku; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getUnit() { return unit; }
    public long getReorderPoint() { return reorderPoint; }
    public long getOnHand() { return onHand; }
    public boolean isActive() { return active; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public long getVersion() { return version; }
    public void update(String sku, String name, String description, String unit, Long reorderPoint, Boolean active) {
        if (sku != null) this.sku = sku;
        if (name != null) this.name = name;
        if (description != null) this.description = description;
        if (unit != null) this.unit = unit;
        if (reorderPoint != null) this.reorderPoint = reorderPoint;
        if (active != null) this.active = active;
    }
    public void receiveStock(long acceptedQuantity) {
        if (acceptedQuantity <= 0 || onHand > Long.MAX_VALUE - acceptedQuantity) throw new IllegalArgumentException("Invalid stock increment");
        onHand += acceptedQuantity;
    }
}
