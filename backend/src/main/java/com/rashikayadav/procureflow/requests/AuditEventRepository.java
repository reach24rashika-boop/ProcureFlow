package com.rashikayadav.procureflow.requests;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import java.util.List;
import java.util.UUID;

public interface AuditEventRepository extends JpaRepository<AuditEvent, UUID> {
    List<AuditEvent> findAllByEntityTypeAndEntityIdOrderByCreatedAtAsc(String type, UUID id);
    @EntityGraph(attributePaths={"actor"}) Page<AuditEvent> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
