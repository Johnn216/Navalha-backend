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
@Table(name = "payments")
public class Payment {

    @Id
    private String id;

    @Column(name = "tenant_id")
    private String tenantId;

    @Column(name = "unit_id")
    private String unitId;

    @Column(name = "appointment_id")
    private String appointmentId;

    @Column(name = "cash_session_id")
    private String cashSessionId;

    private String method;

    @Column(name = "amount_cents")
    private int amountCents;

    @Column(name = "change_cents")
    private Integer changeCents;

    private String status = "PAID";

    @Column(name = "created_at", insertable = false, updatable = false)
    private OffsetDateTime createdAt;
}
