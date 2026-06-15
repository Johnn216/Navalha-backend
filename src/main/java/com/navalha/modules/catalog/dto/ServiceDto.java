package com.navalha.modules.catalog.dto;

import com.navalha.modules.catalog.domain.ServiceEntity;

public record ServiceDto(
        String id,
        String tenantId,
        String unitId,
        String name,
        String category,
        int priceCents,
        int durationMin,
        boolean active) {

    public static ServiceDto from(ServiceEntity s) {
        return new ServiceDto(s.getId(), s.getTenantId(), s.getUnitId(), s.getName(),
                s.getCategory(), s.getPriceCents(), s.getDurationMin(), s.isActive());
    }
}
