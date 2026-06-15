package com.navalha.modules.cash;

import com.navalha.modules.cash.domain.CashSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CashSessionRepository extends JpaRepository<CashSession, String> {

    Optional<CashSession> findFirstByUnitIdAndStatusOrderByOpenedAtDesc(String unitId, String status);

    Optional<CashSession> findByIdAndTenantId(String id, String tenantId);
}
