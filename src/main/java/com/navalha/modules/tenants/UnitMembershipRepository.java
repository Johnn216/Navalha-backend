package com.navalha.modules.tenants;

import com.navalha.modules.tenants.domain.UnitMembership;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UnitMembershipRepository extends JpaRepository<UnitMembership, String> {

    List<UnitMembership> findByUserId(String userId);
}
