package com.navalha.modules.clients;

import com.navalha.modules.clients.domain.LoyaltyCard;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LoyaltyCardRepository extends JpaRepository<LoyaltyCard, String> {

    Optional<LoyaltyCard> findByClientId(String clientId);
}
