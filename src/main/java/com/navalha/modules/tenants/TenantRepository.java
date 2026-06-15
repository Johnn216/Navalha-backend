package com.navalha.modules.tenants;

import com.navalha.modules.tenants.domain.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TenantRepository extends JpaRepository<Tenant, String> {
}
