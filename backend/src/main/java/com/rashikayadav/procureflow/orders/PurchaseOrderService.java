package com.rashikayadav.procureflow.orders;

import com.rashikayadav.procureflow.catalogue.Product;
import com.rashikayadav.procureflow.catalogue.ProductRepository;
import com.rashikayadav.procureflow.common.ConflictException;
import com.rashikayadav.procureflow.common.NotFoundException;
import com.rashikayadav.procureflow.identity.AppUser;
import com.rashikayadav.procureflow.identity.AppUserPrincipal;
import com.rashikayadav.procureflow.identity.AppUserRepository;
import com.rashikayadav.procureflow.requests.*;
import com.rashikayadav.procureflow.vendors.Vendor;
import com.rashikayadav.procureflow.vendors.VendorRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.*;

@Service
public class PurchaseOrderService {
 private final PurchaseOrderRepository orders; private final PurchaseRequestRepository requests; private final VendorRepository vendors;
 private final AppUserRepository users; private final ReceiptRepository receipts; private final ReceiptLineRepository receiptLines;
 private final ProductRepository products; private final StockMovementRepository movements; private final OutboxRepository outbox;
 public PurchaseOrderService(PurchaseOrderRepository orders,PurchaseRequestRepository requests,VendorRepository vendors,AppUserRepository users,ReceiptRepository receipts,ReceiptLineRepository receiptLines,ProductRepository products,StockMovementRepository movements,OutboxRepository outbox){this.orders=orders;this.requests=requests;this.vendors=vendors;this.users=users;this.receipts=receipts;this.receiptLines=receiptLines;this.products=products;this.movements=movements;this.outbox=outbox;}

 @Transactional(readOnly=true) public Page<OrderResponse> list(Pageable pageable){return orders.findAll(pageable).map(o->OrderResponse.from(orders.findDetailedById(o.getId()).orElseThrow(),l->receiptLines.received(l.getId())));}
 @Transactional(readOnly=true) public OrderResponse get(UUID id){PurchaseOrder o=detailed(id);return OrderResponse.from(o,l->receiptLines.received(l.getId()));}
 @Transactional public OrderResponse create(CreateOrderInput input,AppUserPrincipal actor){
  PurchaseRequest request=requests.findDetailedById(input.requestId()).orElseThrow(()->new NotFoundException("REQUEST_NOT_FOUND","Purchase request was not found."));
  if(request.getStatus()!=RequestStatus.APPROVED)throw new ConflictException("REQUEST_NOT_APPROVED","A purchase order can only be created from an approved request.");
  Vendor vendor=vendors.findById(input.vendorId()).filter(Vendor::isActive).orElseThrow(()->new NotFoundException("VENDOR_NOT_FOUND","An active vendor was not found."));
  AppUser user=activeUser(actor.id());String number="PO-"+UUID.randomUUID().toString().substring(0,8).toUpperCase(Locale.ROOT);
  PurchaseOrder order=new PurchaseOrder(number,request,vendor,user);request.getLines().forEach(line->order.addLine(new PurchaseOrderLine(line)));
  try{orders.saveAndFlush(order);}catch(DataIntegrityViolationException ex){throw new ConflictException("ORDER_ALREADY_EXISTS","An order already exists for this request.");}
  return OrderResponse.from(order,l->0);
 }
 @Transactional public OrderResponse send(UUID id){PurchaseOrder order=detailed(id);if(order.getStatus()!=OrderStatus.DRAFT)throw new ConflictException("INVALID_ORDER_STATE","Only a draft purchase order can be sent.");
  String email=order.getVendor().getEmail();if(email==null||email.isBlank())throw new ConflictException("VENDOR_EMAIL_REQUIRED","Add a vendor email before sending this order.");
  order.markSent();outbox.saveAndFlush(new OutboxEvent("PO_SENT:"+order.getId(),"PURCHASE_ORDER_SENT",order.getId(),email,Map.of("orderNumber",order.getOrderNumber(),"vendor",order.getVendor().getName())));
  return OrderResponse.from(order,l->0);
 }
 @Transactional public ReceiptResponse receive(UUID id,String key,ReceiptInput input,AppUserPrincipal actor){
  if(key==null||!key.matches("[A-Za-z0-9._:-]{8,120}"))throw new ConflictException("IDEMPOTENCY_KEY_INVALID","Provide an idempotency key of 8 to 120 safe characters.");
  PurchaseOrder locked=orders.findByIdForUpdate(id).orElseThrow(()->new NotFoundException("ORDER_NOT_FOUND","Purchase order was not found."));
  PurchaseOrder order=detailed(locked.getId());String hash=hash(input);
  Optional<Receipt> prior=receipts.findDetailedByKey(key);if(prior.isPresent()){if(!prior.get().getOrder().getId().equals(id)||!prior.get().getPayloadHash().equals(hash))throw new ConflictException("IDEMPOTENCY_KEY_REUSED","This idempotency key was already used for a different receipt.");return ReceiptResponse.from(prior.get());}
  if(order.getStatus()!=OrderStatus.SENT&&order.getStatus()!=OrderStatus.PARTIALLY_RECEIVED)throw new ConflictException("INVALID_ORDER_STATE","Only a sent order can receive goods.");
  Map<UUID,PurchaseOrderLine> byId=new HashMap<>();order.getLines().forEach(l->byId.put(l.getId(),l));Set<UUID> unique=new HashSet<>();
  for(ReceiptLineInput line:input.lines()){PurchaseOrderLine poLine=byId.get(line.purchaseOrderLineId());if(poLine==null)throw new NotFoundException("ORDER_LINE_NOT_FOUND","A purchase order line was not found.");if(!unique.add(line.purchaseOrderLineId()))throw new ConflictException("DUPLICATE_RECEIPT_LINE","Each order line may appear once per receipt.");long incoming=line.acceptedQuantity()+line.rejectedQuantity();if(incoming<=0||receiptLines.received(poLine.getId())+incoming>poLine.getOrderedQuantity())throw new ConflictException("OVER_RECEIPT","Received quantity cannot exceed the order quantity.");}
  List<ReceiptLineInput> sorted=input.lines().stream().sorted(Comparator.comparing(x->byId.get(x.purchaseOrderLineId()).getProduct().getId())).toList();
  AppUser receiver=activeUser(actor.id());Receipt receipt=new Receipt(order,key,hash,input.reference()==null?null:input.reference().trim(),receiver);
  try{receipts.saveAndFlush(receipt);}catch(DataIntegrityViolationException ex){throw new ConflictException("IDEMPOTENCY_KEY_REUSED","This idempotency key has already been used.");}
  for(ReceiptLineInput inputLine:sorted){PurchaseOrderLine poLine=byId.get(inputLine.purchaseOrderLineId());receipt.addLine(new ReceiptLine(poLine,inputLine.acceptedQuantity(),inputLine.rejectedQuantity()));if(inputLine.acceptedQuantity()>0){Product product=products.findByIdForUpdate(poLine.getProduct().getId()).orElseThrow(()->new NotFoundException("PRODUCT_NOT_FOUND","Product was not found."));product.receiveStock(inputLine.acceptedQuantity());movements.save(new StockMovement(product,inputLine.acceptedQuantity(),receipt.getId(),receiver));}}
  receipts.flush();products.flush();movements.flush();
  boolean complete=true;for(PurchaseOrderLine line:order.getLines())if(receiptLines.received(line.getId())<line.getOrderedQuantity())complete=false;
  order.markReceived(!complete);orders.flush();return ReceiptResponse.from(receipt);
 }
 @Transactional(readOnly=true) public Page<StockMovementResponse> stockMovements(Pageable pageable){return movements.findAllByOrderByCreatedAtDesc(pageable).map(StockMovementResponse::from);}
 private PurchaseOrder detailed(UUID id){return orders.findDetailedById(id).orElseThrow(()->new NotFoundException("ORDER_NOT_FOUND","Purchase order was not found."));}
 private AppUser activeUser(UUID id){AppUser u=users.findById(id).orElseThrow(()->new NotFoundException("USER_NOT_FOUND","User was not found."));if(!u.isActive())throw new org.springframework.security.access.AccessDeniedException("Inactive account");return u;}
 private String hash(ReceiptInput input){try{MessageDigest md=MessageDigest.getInstance("SHA-256");String canonical=(input.reference()==null?"":input.reference().trim())+"|"+input.lines().stream().sorted(Comparator.comparing(ReceiptLineInput::purchaseOrderLineId)).map(l->l.purchaseOrderLineId()+":"+l.acceptedQuantity()+":"+l.rejectedQuantity()).reduce((a,b)->a+"|"+b).orElse("");return HexFormat.of().formatHex(md.digest(canonical.getBytes(StandardCharsets.UTF_8)));}catch(NoSuchAlgorithmException e){throw new IllegalStateException(e);}}
}
