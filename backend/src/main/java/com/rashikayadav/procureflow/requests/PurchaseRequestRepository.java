package com.rashikayadav.procureflow.requests;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface PurchaseRequestRepository extends JpaRepository<PurchaseRequest, UUID> {
    @EntityGraph(attributePaths = {"requester", "lines", "lines.product"})
    Optional<PurchaseRequest> findDetailedById(UUID id);
    @EntityGraph(attributePaths = {"requester", "lines", "lines.product"})
    Page<PurchaseRequest> findAllByRequesterId(UUID id, Pageable pageable);
    @EntityGraph(attributePaths = {"requester", "lines", "lines.product"})
    Page<PurchaseRequest> findAllByStatus(RequestStatus status, Pageable pageable);
    @Override @EntityGraph(attributePaths = {"requester", "lines", "lines.product"}) Page<PurchaseRequest> findAll(Pageable pageable);
    long countByStatus(RequestStatus status);
}
