package com.navalha.modules.onboarding;

import com.navalha.modules.onboarding.domain.OnboardingState;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OnboardingRepository extends JpaRepository<OnboardingState, String> {

    Optional<OnboardingState> findByTenantId(String tenantId);
}
