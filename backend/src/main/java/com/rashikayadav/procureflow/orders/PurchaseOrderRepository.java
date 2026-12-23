package com.rashikayadav.procureflow.orders;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import java.util.UUID;
public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder,UUID>{
 @EntityGraph(attributePaths={"request","request.requester","vendor","lines","lines.product"}) Optional<PurchaseOrder> findDetailedById(UUID id);
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select o from PurchaseOrder o where o.id=:id") Optional<PurchaseOrder> findByIdForUpdate(@Param("id") UUID id);
 long countByStatus(OrderStatus status);
}
