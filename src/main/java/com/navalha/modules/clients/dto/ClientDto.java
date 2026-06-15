package com.navalha.modules.clients.dto;

import com.navalha.modules.clients.domain.Client;

import java.time.LocalDate;

public record ClientDto(
        String id,
        String tenantId,
        String name,
        String phone,
        String email,
        LocalDate since,
        String segment,
        int noShowCount,
        int totalVisits,
        boolean blocked,
        String preferredBarberId,
        String notes) {

    public static ClientDto from(Client c) {
        return new ClientDto(c.getId(), c.getTenantId(), c.getName(), c.getPhone(), c.getEmail(),
                c.getSince(), c.getSegment(), c.getNoShowCount(), c.getTotalVisits(),
                c.isBlocked(), c.getPreferredBarberId(), c.getNotes());
    }
}
