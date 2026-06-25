package com.navalha.modules.metrics.dto;

public record OverviewDto(
        long revenueCents,
        int revenueDeltaPct,
        int occupancyPct,
        long avgTicketCents,
        double noShowPct) {
}
