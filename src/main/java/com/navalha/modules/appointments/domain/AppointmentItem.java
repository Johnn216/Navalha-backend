package com.navalha.modules.appointments.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "appointment_items")
public class AppointmentItem {

    @Id
    private String id;

    @Column(name = "appointment_id")
    private String appointmentId;

    @Column(name = "service_id")
    private String serviceId;

    @Column(name = "price_cents")
    private int priceCents;

    @Column(name = "duration_min")
    private int durationMin;
}
