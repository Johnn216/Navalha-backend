package com.navalha.modules.cash.dto;

import com.navalha.modules.cash.domain.Payment;

public record PaymentDto(
        String id,
        String appointmentId,
        String cashSessionId,
        String method,
        int amountCents,
        Integer changeCents,
        String status) {

    public static PaymentDto from(Payment p) {
        return new PaymentDto(p.getId(), p.getAppointmentId(), p.getCashSessionId(),
                p.getMethod(), p.getAmountCents(), p.getChangeCents(), p.getStatus());
    }
}
