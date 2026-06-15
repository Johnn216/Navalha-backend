package com.navalha.modules.appointments.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
@Entity
@Table(name = "appointments")
public class Appointment {

    @Id
    private String id;

    @Column(name = "tenant_id")
    private String tenantId;

    @Column(name = "unit_id")
    private String unitId;

    private String code;

    @Column(name = "client_id")
    private String clientId;

    @Column(name = "barber_id")
    private String barberId;

    @Column(name = "starts_at")
    private OffsetDateTime startsAt;

    @Column(name = "duration_min")
    private int durationMin;

    private String status = "PENDING";

    @Column(name = "total_cents")
    private int totalCents;

    private String source = "RECEPTION";

    @Column(name = "no_show_risk")
    private BigDecimal noShowRisk;

    @Column(name = "created_at", insertable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;
}
