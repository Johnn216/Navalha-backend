package com.navalha.modules.waitlist.dto;

public record WaitlistItemDto(
        String id,
        String clientId,
        String clientName,
        String serviceId,
        String serviceName,
        String preferredBarberId,
        String createdAt) {
}
