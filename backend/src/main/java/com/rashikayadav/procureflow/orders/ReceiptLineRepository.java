package com.rashikayadav.procureflow.orders;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.UUID;
public interface ReceiptLineRepository extends JpaRepository<ReceiptLine,UUID>{
 @Query("select coalesce(sum(r.acceptedQuantity+r.rejectedQuantity),0) from ReceiptLine r where r.orderLine.id=:line") long received(@Param("line") UUID line);
}
