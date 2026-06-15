package com.navalha.modules.catalog;

import com.navalha.modules.catalog.domain.ServiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ServiceRepository extends JpaRepository<ServiceEntity, String> {

    List<ServiceEntity> findByTenantId(String tenantId);

    List<ServiceEntity> findByUnitId(String unitId);

    Optional<ServiceEntity> findByIdAndTenantId(String id, String tenantId);
}
