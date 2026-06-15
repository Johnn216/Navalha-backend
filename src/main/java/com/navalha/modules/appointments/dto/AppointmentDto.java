package com.navalha.modules.appointments.dto;

import com.navalha.modules.appointments.domain.Appointment;
import com.navalha.modules.clients.dto.ClientDto;
import com.navalha.modules.team.dto.BarberDto;

import java.math.BigDecimal;
import java.util.List;

public record AppointmentDto(
        String id,
        String tenantId,
        String unitId,
        String code,
        String clientId,
        String barberId,
        String startsAt,
        int durationMin,
        String status,
        int totalCents,
        String source,
        BigDecimal noShowRisk,
        List<String> serviceIds,
        ClientDto client,
        BarberDto barber) {

    public static AppointmentDto of(Appointment a, List<String> serviceIds, ClientDto client, BarberDto barber) {
        return new AppointmentDto(
                a.getId(), a.getTenantId(), a.getUnitId(), a.getCode(), a.getClientId(), a.getBarberId(),
                a.getStartsAt() != null ? a.getStartsAt().toString() : null, a.getDurationMin(),
                a.getStatus(), a.getTotalCents(), a.getSource(), a.getNoShowRisk(),
                serviceIds, client, barber);
    }
}
