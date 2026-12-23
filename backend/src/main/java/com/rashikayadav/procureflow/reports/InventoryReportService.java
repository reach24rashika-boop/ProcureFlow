package com.rashikayadav.procureflow.reports;
import com.rashikayadav.procureflow.catalogue.ProductRepository;
import com.rashikayadav.procureflow.orders.OrderStatus;
import com.rashikayadav.procureflow.orders.OutboxRepository;
import com.rashikayadav.procureflow.orders.PurchaseOrderRepository;
import com.rashikayadav.procureflow.requests.AuditEventRepository;
import com.rashikayadav.procureflow.requests.PurchaseRequestRepository;
import com.rashikayadav.procureflow.requests.RequestStatus;
import com.rashikayadav.procureflow.vendors.VendorRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.List;
@Service public class InventoryReportService{
 private final ProductRepository products;private final VendorRepository vendors;private final PurchaseRequestRepository requests;private final PurchaseOrderRepository orders;private final OutboxRepository outbox;private final AuditEventRepository audit;
 public InventoryReportService(ProductRepository products,VendorRepository vendors,PurchaseRequestRepository requests,PurchaseOrderRepository orders,OutboxRepository outbox,AuditEventRepository audit){this.products=products;this.vendors=vendors;this.requests=requests;this.orders=orders;this.outbox=outbox;this.audit=audit;}
 @Transactional(readOnly=true) public List<StockReportRow> stock(){return products.findActive(Sort.by(Sort.Direction.ASC,"sku")).stream().map(p->new StockReportRow(p.getId(),p.getSku(),p.getName(),p.getUnit(),p.getOnHand(),p.getReorderPoint(),p.getOnHand()<=p.getReorderPoint())).toList();}
 @Transactional(readOnly=true) public SummaryReport summary(){return new SummaryReport(products.countByActiveTrue(),vendors.countByActiveTrue(),products.totalActiveStock(),products.countAtOrBelowReorderPoint(),requests.countByStatus(RequestStatus.SUBMITTED),requests.countByStatus(RequestStatus.APPROVED),orders.countByStatus(OrderStatus.DRAFT)+orders.countByStatus(OrderStatus.SENT)+orders.countByStatus(OrderStatus.PARTIALLY_RECEIVED),outbox.countByState("PENDING")+outbox.countByState("FAILED"),Instant.now());}
 @Transactional(readOnly=true) public Page<ActivityResponse> activity(Pageable pageable){return audit.findAllByOrderByCreatedAtDesc(pageable).map(ActivityResponse::from);}
}
