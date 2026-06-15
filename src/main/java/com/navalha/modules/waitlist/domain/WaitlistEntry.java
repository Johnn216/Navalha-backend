package com.navalha.modules.waitlist.domain;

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
@Table(name = "waitlist_entries")
public class WaitlistEntry {

    @Id
    private String id;

    @Column(name = "tenant_id")
    private String tenantId;

    @Column(name = "unit_id")
    private String unitId;

    @Column(name = "client_id")
    private String clientId;

    @Column(name = "service_id")
    private String serviceId;

    @Column(name = "preferred_barber_id")
    private String preferredBarberId;

    private String status = "WAITING";

    @Column(name = "created_at", insertable = false, updatable = false)
    private OffsetDateTime createdAt;
}
