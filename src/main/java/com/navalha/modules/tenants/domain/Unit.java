package com.navalha.modules.tenants.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;
import java.util.Map;

@Getter
@Setter
@Entity
@Table(name = "units")
public class Unit {

    @Id
    private String id;

    @Column(name = "tenant_id")
    private String tenantId;

    private String name;

    private String slug;

    private String address;

    private String city;

    private String state;

    private String timezone = "America/Sao_Paulo";

    @Column(name = "public_booking_enabled")
    private boolean publicBookingEnabled = true;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "opening_hours")
    private Map<String, Object> openingHours;

    @Column(name = "created_at", insertable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;
}
