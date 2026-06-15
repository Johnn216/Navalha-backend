package com.navalha.modules.clients.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.OffsetDateTime;

@Getter
@Setter
@Entity
@Table(name = "clients")
public class Client {

    @Id
    private String id;

    @Column(name = "tenant_id")
    private String tenantId;

    private String name;

    private String phone;

    private String email;

    private LocalDate since;

    private String segment = "NORMAL";

    @Column(name = "no_show_count")
    private int noShowCount;

    @Column(name = "total_visits")
    private int totalVisits;

    private boolean blocked;

    @Column(name = "preferred_barber_id")
    private String preferredBarberId;

    private String notes;

    @Column(name = "created_at", insertable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;
}
