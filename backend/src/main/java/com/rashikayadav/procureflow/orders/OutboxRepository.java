package com.rashikayadav.procureflow.orders;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
public interface OutboxRepository extends JpaRepository<OutboxEvent,UUID>{
 long countByState(String state);
 @Query("select e.id from OutboxEvent e where e.state in ('PENDING','FAILED') and e.attempts < 8 and e.nextAttemptAt <= :now order by e.createdAt") List<UUID> dueIds(@Param("now") Instant now,Pageable pageable);
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select e from OutboxEvent e where e.id=:id") Optional<OutboxEvent> findByIdForUpdate(@Param("id") UUID id);
}
