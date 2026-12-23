package com.rashikayadav.procureflow.requests;

import com.rashikayadav.procureflow.catalogue.Product;
import jakarta.persistence.*;
import java.util.UUID;

@Entity @Table(name = "purchase_request_lines")
public class PurchaseRequestLine {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "request_id", nullable = false) private PurchaseRequest request;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "product_id", nullable = false, updatable = false) private Product product;
    @Column(name = "product_sku_snapshot", nullable = false, length = 64) private String productSkuSnapshot;
    @Column(name = "product_name_snapshot", nullable = false, length = 120) private String productNameSnapshot;
    @Column(nullable = false) private long quantity;
    @Column(name = "estimated_unit_price_minor", nullable = false) private long estimatedUnitPriceMinor;
    protected PurchaseRequestLine() {}
    public PurchaseRequestLine(Product product, long quantity, long price) { this.product = product; this.productSkuSnapshot = product.getSku(); this.productNameSnapshot = product.getName(); this.quantity = quantity; this.estimatedUnitPriceMinor = price; }
    void attach(PurchaseRequest request) { this.request = request; }
    public UUID getId() { return id; } public Product getProduct() { return product; } public String getProductSkuSnapshot() { return productSkuSnapshot; }
    public String getProductNameSnapshot() { return productNameSnapshot; } public long getQuantity() { return quantity; } public long getEstimatedUnitPriceMinor() { return estimatedUnitPriceMinor; }
}
