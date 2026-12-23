package com.rashikayadav.procureflow.catalogue;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import org.springframework.data.domain.Sort;

import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID> {
    Optional<Product> findBySkuIgnoreCase(String sku);
    @Query("select p from Product p where p.active = true") java.util.List<Product> findActive(Sort sort);
    @Query("select coalesce(sum(p.onHand),0) from Product p where p.active = true") long totalActiveStock();
    long countByActiveTrue();
    @Query("select count(p) from Product p where p.active=true and p.onHand <= p.reorderPoint") long countAtOrBelowReorderPoint();
    @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select p from Product p where p.id = :id") Optional<Product> findByIdForUpdate(@Param("id") UUID id);
    @Query("select p from Product p where (:query is null or lower(p.name) like lower(concat('%', :query, '%')) " +
            "or lower(p.sku) like lower(concat('%', :query, '%'))) and (:includeInactive = true or p.active = true)")
    Page<Product> search(@Param("query") String query, @Param("includeInactive") boolean includeInactive, Pageable pageable);
}
