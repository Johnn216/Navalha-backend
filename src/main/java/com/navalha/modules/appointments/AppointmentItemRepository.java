package com.navalha.modules.appointments;

import com.navalha.modules.appointments.domain.AppointmentItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AppointmentItemRepository extends JpaRepository<AppointmentItem, String> {

    List<AppointmentItem> findByAppointmentId(String appointmentId);
}
