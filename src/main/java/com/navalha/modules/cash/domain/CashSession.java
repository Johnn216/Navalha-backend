package com.navalha.modules.cash.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
@Entity
@Table(name = "cash_sessions")
public class CashSession {

    @Id
    private String id;

    @Column(name = "tenant_id")
    private String tenantId;

    @Column(name = "unit_id")
    private String unitId;

    @Column(name = "opened_by")
    private String openedBy;

    @Column(name = "opened_at", insertable = false, updatable = false)
    private OffsetDateTime openedAt;

    @Column(name = "closed_at")
    private OffsetDateTime closedAt;

    @Column(name = "opening_float_cents")
    private int openingFloatCents;

    @Column(name = "expected_cents")
    private Integer expectedCents;

    @Column(name = "counted_cents")
    private Integer countedCents;

    private String status = "OPEN";
}
