package com.navalha.modules.team;

import com.navalha.modules.team.domain.BarberProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BarberProfileRepository extends JpaRepository<BarberProfile, String> {

    List<BarberProfile> findByTenantId(String tenantId);

    List<BarberProfile> findByUnitId(String unitId);

    Optional<BarberProfile> findByIdAndTenantId(String id, String tenantId);

    Optional<BarberProfile> findByUserId(String userId);

    Optional<BarberProfile> findByPublicSlug(String publicSlug);
}
