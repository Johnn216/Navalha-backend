package com.navalha.modules.clients.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "loyalty_cards")
public class LoyaltyCard {

    @Id
    private String id;

    @Column(name = "tenant_id")
    private String tenantId;

    @Column(name = "client_id")
    private String clientId;

    private int stamps;

    private int target = 10;

    @Column(name = "rewards_available")
    private int rewardsAvailable;
}
