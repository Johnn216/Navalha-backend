package com.navalha.modules.clients.dto;

import com.navalha.modules.clients.domain.LoyaltyCard;

public record LoyaltyDto(String clientId, int stamps, int target, int rewardsAvailable) {

    public static LoyaltyDto from(LoyaltyCard c) {
        return new LoyaltyDto(c.getClientId(), c.getStamps(), c.getTarget(), c.getRewardsAvailable());
    }
}
