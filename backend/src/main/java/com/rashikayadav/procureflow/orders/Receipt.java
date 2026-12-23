package com.rashikayadav.procureflow.orders;
import com.rashikayadav.procureflow.identity.AppUser;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
@Entity @Table(name="receipts")
public class Receipt{
 @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="purchase_order_id",nullable=false) private PurchaseOrder order;
 @Column(name="idempotency_key",nullable=false,unique=true,length=120) private String key;
 @Column(name="payload_hash",nullable=false,length=64) private String payloadHash;
 @Column(length=120) private String reference;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="received_by",nullable=false) private AppUser receivedBy;
 @OneToMany(mappedBy="receipt",cascade=CascadeType.ALL,orphanRemoval=true,fetch=FetchType.LAZY) private List<ReceiptLine> lines=new ArrayList<>();
 @Column(name="received_at",nullable=false,updatable=false) private Instant receivedAt=Instant.now();
 protected Receipt(){}
 public Receipt(PurchaseOrder order,String key,String hash,String reference,AppUser actor){this.order=order;this.key=key;this.payloadHash=hash;this.reference=reference;this.receivedBy=actor;}
 public void addLine(ReceiptLine line){lines.add(line);line.attach(this);}
 public UUID getId(){return id;} public PurchaseOrder getOrder(){return order;} public String getKey(){return key;} public String getPayloadHash(){return payloadHash;} public String getReference(){return reference;} public List<ReceiptLine> getLines(){return lines;} public Instant getReceivedAt(){return receivedAt;}
}
