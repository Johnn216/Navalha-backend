package com.navalha.modules.tenants.dto;

import com.navalha.modules.tenants.domain.Unit;

import java.util.Map;

public record UnitDto(
        String id,
        String tenantId,
        String name,
        String slug,
        String address,
        String city,
        String state,
        String timezone,
        boolean publicBookingEnabled,
        Map<String, Object> openingHours) {

    public static UnitDto from(Unit u) {
        return new UnitDto(u.getId(), u.getTenantId(), u.getName(), u.getSlug(),
                u.getAddress(), u.getCity(), u.getState(), u.getTimezone(),
                u.isPublicBookingEnabled(), u.getOpeningHours());
    }
}
