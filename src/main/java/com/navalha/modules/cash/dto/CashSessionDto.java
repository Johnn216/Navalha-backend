package com.navalha.modules.cash.dto;

import com.navalha.modules.cash.domain.CashSession;

public record CashSessionDto(
        String id,
        String unitId,
        String openedBy,
        String openedAt,
        String closedAt,
        int openingFloatCents,
        Integer expectedCents,
        Integer countedCents,
        String status) {

    public static CashSessionDto from(CashSession s) {
        return new CashSessionDto(
                s.getId(), s.getUnitId(), s.getOpenedBy(),
                s.getOpenedAt() != null ? s.getOpenedAt().toString() : null,
                s.getClosedAt() != null ? s.getClosedAt().toString() : null,
                s.getOpeningFloatCents(), s.getExpectedCents(), s.getCountedCents(), s.getStatus());
    }
}
