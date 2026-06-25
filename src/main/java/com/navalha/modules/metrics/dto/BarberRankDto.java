package com.navalha.modules.metrics.dto;

public record BarberRankDto(
        String barberId,
        String displayName,
        long revenueCents,
        long cuts,
        int occupancyPct,
        int deltaPct) {
}
