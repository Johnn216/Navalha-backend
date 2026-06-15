package com.navalha.modules.team.dto;

import com.navalha.modules.team.domain.BarberProfile;

import java.math.BigDecimal;
import java.util.List;

public record BarberDto(
        String id,
        String userId,
        String displayName,
        String bio,
        List<String> specialties,
        String publicSlug,
        BigDecimal ratingAvg,
        String unitId,
        String avatarUrl) {

    public static BarberDto from(BarberProfile b) {
        return new BarberDto(b.getId(), b.getUserId(), b.getDisplayName(), b.getBio(),
                b.getSpecialties(), b.getPublicSlug(), b.getRatingAvg(), b.getUnitId(), b.getAvatarUrl());
    }
}
