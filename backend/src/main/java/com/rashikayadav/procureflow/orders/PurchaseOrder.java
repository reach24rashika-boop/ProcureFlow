package com.rashikayadav.procureflow.orders;

import com.rashikayadav.procureflow.identity.AppUser;
import com.rashikayadav.procureflow.requests.PurchaseRequest;
import com.rashikayadav.procureflow.vendors.Vendor;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity @Table(name="purchase_orders")
public class PurchaseOrder {
 @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
 @Column(name="order_number",nullable=false,unique=true,length=32) private String orderNumber;
 @OneToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="request_id",nullable=false,unique=true) private PurchaseRequest request;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="vendor_id",nullable=false) private Vendor vendor;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=24) private OrderStatus status=OrderStatus.DRAFT;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="created_by",nullable=false) private AppUser createdBy;
 @OneToMany(mappedBy="order",cascade=CascadeType.ALL,orphanRemoval=true,fetch=FetchType.LAZY) private List<PurchaseOrderLine> lines=new ArrayList<>();
 @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
 @Column(name="updated_at",nullable=false) private Instant updatedAt;
 @Column(name="sent_at") private Instant sentAt;
 @Version private long version;
 protected PurchaseOrder() {}
 public PurchaseOrder(String number,PurchaseRequest request,Vendor vendor,AppUser actor){this.orderNumber=number;this.request=request;this.vendor=vendor;this.createdBy=actor;}
 public void addLine(PurchaseOrderLine line){lines.add(line);line.attach(this);}
 public void markSent(){status=OrderStatus.SENT;sentAt=Instant.now();}
 public void markReceived(boolean partial){status=partial?OrderStatus.PARTIALLY_RECEIVED:OrderStatus.RECEIVED;}
 @PrePersist void insert(){createdAt=updatedAt=Instant.now();} @PreUpdate void updateTimestamp(){updatedAt=Instant.now();}
 public UUID getId(){return id;} public String getOrderNumber(){return orderNumber;} public PurchaseRequest getRequest(){return request;} public Vendor getVendor(){return vendor;}
 public OrderStatus getStatus(){return status;} public List<PurchaseOrderLine> getLines(){return lines;} public Instant getCreatedAt(){return createdAt;} public Instant getSentAt(){return sentAt;} public long getVersion(){return version;}
}
