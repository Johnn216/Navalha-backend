package com.navalha.modules.publicapi.dto;

import com.navalha.modules.catalog.dto.ServiceDto;
import com.navalha.modules.team.dto.BarberDto;

import java.math.BigDecimal;
import java.util.List;

public record PublicUnitDto(
        String id,
        String name,
        String slug,
        String city,
        BigDecimal ratingAvg,
        List<BarberDto> barbers,
        List<ServiceDto> services) {
}
