package com.rashikayadav.procureflow.orders;
import jakarta.persistence.*;
import java.util.UUID;
@Entity @Table(name="receipt_lines")
public class ReceiptLine{
 @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="receipt_id",nullable=false) private Receipt receipt;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="purchase_order_line_id",nullable=false) private PurchaseOrderLine orderLine;
 @Column(name="accepted_quantity",nullable=false) private long acceptedQuantity;
 @Column(name="rejected_quantity",nullable=false) private long rejectedQuantity;
 protected ReceiptLine(){}
 public ReceiptLine(PurchaseOrderLine line,long accepted,long rejected){orderLine=line;acceptedQuantity=accepted;rejectedQuantity=rejected;}
 void attach(Receipt value){receipt=value;}
 public UUID getId(){return id;} public PurchaseOrderLine getOrderLine(){return orderLine;} public long getAcceptedQuantity(){return acceptedQuantity;} public long getRejectedQuantity(){return rejectedQuantity;}
}
