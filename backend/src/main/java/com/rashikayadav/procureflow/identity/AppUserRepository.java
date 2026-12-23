package com.rashikayadav.procureflow.identity;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface AppUserRepository extends JpaRepository<AppUser, UUID> {
    Optional<AppUser> findByEmailIgnoreCase(String email);

    @Query("select u from AppUser u where (:query is null or lower(u.email) like lower(concat('%', :query, '%'))) " +
            "and (:includeInactive = true or u.active = true)")
    Page<AppUser> search(@Param("query") String query, @Param("includeInactive") boolean includeInactive, Pageable pageable);

    @Query("select count(u) from AppUser u join u.roles role where u.active = true and role = :role")
    long countActiveWithRole(@Param("role") Role role);
}
