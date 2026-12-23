package com.rashikayadav.procureflow.orders;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface StockMovementRepository extends JpaRepository<StockMovement,UUID>{
 @EntityGraph(attributePaths={"product","actor"}) Page<StockMovement> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
