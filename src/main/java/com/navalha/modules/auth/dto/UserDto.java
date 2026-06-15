package com.navalha.modules.auth.dto;

import com.navalha.modules.auth.domain.User;

public record UserDto(
        String id,
        String tenantId,
        String name,
        String email,
        String phone,
        String role,
        String avatarUrl) {

    public static UserDto from(User u) {
        return new UserDto(u.getId(), u.getTenantId(), u.getName(), u.getEmail(),
                u.getPhone(), u.getRole(), u.getAvatarUrl());
    }
}
