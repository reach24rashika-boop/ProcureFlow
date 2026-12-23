package com.rashikayadav.procureflow.orders;
import com.rashikayadav.procureflow.catalogue.Product;
import com.rashikayadav.procureflow.requests.PurchaseRequestLine;
import jakarta.persistence.*;
import java.util.UUID;
@Entity @Table(name="purchase_order_lines")
public class PurchaseOrderLine {
 @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="purchase_order_id",nullable=false) private PurchaseOrder order;
 @OneToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="request_line_id",nullable=false) private PurchaseRequestLine requestLine;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="product_id",nullable=false) private Product product;
 @Column(name="sku_snapshot",nullable=false,length=64) private String sku;
 @Column(name="product_name_snapshot",nullable=false,length=120) private String productName;
 @Column(name="unit_snapshot",nullable=false,length=24) private String unit;
 @Column(name="ordered_quantity",nullable=false) private long orderedQuantity;
 @Column(name="unit_price_minor",nullable=false) private long unitPriceMinor;
 protected PurchaseOrderLine(){}
 public PurchaseOrderLine(PurchaseRequestLine source){requestLine=source;product=source.getProduct();sku=source.getProductSkuSnapshot();productName=source.getProductNameSnapshot();unit=source.getProduct().getUnit();orderedQuantity=source.getQuantity();unitPriceMinor=source.getEstimatedUnitPriceMinor();}
 void attach(PurchaseOrder value){order=value;}
 public UUID getId(){return id;} public Product getProduct(){return product;} public String getSku(){return sku;} public String getProductName(){return productName;} public String getUnit(){return unit;} public long getOrderedQuantity(){return orderedQuantity;} public long getUnitPriceMinor(){return unitPriceMinor;}
}
