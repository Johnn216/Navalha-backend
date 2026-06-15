package com.navalha.modules.tenants.dto;

import com.navalha.modules.tenants.domain.Tenant;

public record TenantDto(
        String id,
        String name,
        String theme,
        String plan,
        String status) {

    public static TenantDto from(Tenant t) {
        return new TenantDto(t.getId(), t.getName(), t.getTheme(), t.getPlan(), t.getStatus());
    }
}
