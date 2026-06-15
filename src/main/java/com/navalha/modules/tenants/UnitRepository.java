package com.navalha.modules.tenants;

import com.navalha.modules.tenants.domain.Unit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UnitRepository extends JpaRepository<Unit, String> {

    List<Unit> findByTenantId(String tenantId);

    Optional<Unit> findBySlug(String slug);

    Optional<Unit> findByIdAndTenantId(String id, String tenantId);

    List<Unit> findByPublicBookingEnabledTrue();
}
