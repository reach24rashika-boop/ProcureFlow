package com.rashikayadav.procureflow.vendors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface VendorRepository extends JpaRepository<Vendor, UUID> {
    java.util.Optional<Vendor> findByEmailIgnoreCase(String email);
    long countByActiveTrue();
    @Query("select v from Vendor v where (:query is null or lower(v.name) like lower(concat('%', :query, '%')) " +
            "or lower(coalesce(v.email, '')) like lower(concat('%', :query, '%'))) and (:includeInactive = true or v.active = true)")
    Page<Vendor> search(@Param("query") String query, @Param("includeInactive") boolean includeInactive, Pageable pageable);
}
