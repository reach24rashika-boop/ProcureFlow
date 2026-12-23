package com.rashikayadav.procureflow.orders;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;
public interface ReceiptRepository extends JpaRepository<Receipt,UUID>{
 @EntityGraph(attributePaths={"order","lines","lines.orderLine"}) Optional<Receipt> findDetailedByKey(String key);
}
