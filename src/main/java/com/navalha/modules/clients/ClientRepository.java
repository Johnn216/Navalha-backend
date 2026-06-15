package com.navalha.modules.clients;

import com.navalha.modules.clients.domain.Client;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, String> {

    Optional<Client> findByIdAndTenantId(String id, String tenantId);

    Optional<Client> findByTenantIdAndPhone(String tenantId, String phone);

    @Query("""
            SELECT c FROM Client c
            WHERE c.tenantId = :tenantId
              AND (:q IS NULL OR LOWER(c.name) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR c.phone LIKE CONCAT('%', :q, '%'))
              AND (:segment IS NULL OR c.segment = :segment)
            ORDER BY c.name ASC
            """)
    Page<Client> search(@Param("tenantId") String tenantId,
                        @Param("q") String q,
                        @Param("segment") String segment,
                        Pageable pageable);
}
