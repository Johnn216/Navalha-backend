package com.navalha.modules.appointments;

import com.navalha.modules.appointments.domain.Appointment;
import com.navalha.modules.appointments.dto.SlotDto;
import com.navalha.modules.catalog.ServiceRepository;
import com.navalha.modules.team.BarberProfileRepository;
import com.navalha.modules.team.TimeBlockRepository;
import com.navalha.modules.team.WorkShiftRepository;
import com.navalha.modules.team.domain.TimeBlock;
import com.navalha.modules.team.domain.WorkShift;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

/** Generates booking slots: shifts minus time blocks minus existing appointments. */
@Service
public class AvailabilityService {

    private static final ZoneId SP = ZoneId.of("America/Sao_Paulo");
    private static final int STEP_MIN = 30;

    private final WorkShiftRepository shifts;
    private final TimeBlockRepository blocks;
    private final AppointmentRepository appointments;
    private final ServiceRepository services;
    private final BarberProfileRepository barbers;

    public AvailabilityService(WorkShiftRepository shifts, TimeBlockRepository blocks,
                               AppointmentRepository appointments, ServiceRepository services,
                               BarberProfileRepository barbers) {
        this.shifts = shifts;
        this.blocks = blocks;
        this.appointments = appointments;
        this.services = services;
        this.barbers = barbers;
    }

    @Transactional(readOnly = true)
    public List<SlotDto> slots(String barberId, String serviceId, LocalDate date) {
        int durationMin = resolveDuration(serviceId);
        int weekday = date.getDayOfWeek().getValue() % 7; // 0=Sun..6=Sat

        List<WorkShift> dayShifts = barberId != null
                ? shifts.findByBarberIdAndWeekday(barberId, weekday)
                : List.of();

        OffsetDateTime dayStart = date.atStartOfDay(SP).toOffsetDateTime();
        OffsetDateTime dayEnd = dayStart.plusDays(1);

        List<Appointment> taken = barberId != null
                ? appointments.findByBarberIdAndStartsAtBetween(barberId, dayStart, dayEnd).stream()
                    .filter(a -> !"CANCELED".equals(a.getStatus()) && !"NO_SHOW".equals(a.getStatus()))
                    .toList()
                : List.of();

        List<TimeBlock> dayBlocks = barberId != null
                ? blocks.findByBarberIdAndStartsAtBetween(barberId, dayStart, dayEnd)
                : List.of();

        List<SlotDto> slots = new ArrayList<>();
        for (WorkShift shift : dayShifts) {
            LocalTime t = shift.getStartTime();
            while (!t.isAfter(shift.getEndTime())) {
                OffsetDateTime slotStart = date.atTime(t).atZone(SP).toOffsetDateTime();
                OffsetDateTime slotEnd = slotStart.plusMinutes(durationMin);
                String status = isTaken(slotStart, slotEnd, taken, dayBlocks) ? "TAKEN" : "AVAILABLE";
                slots.add(new SlotDto(slotStart.toString(), status));
                t = t.plusMinutes(STEP_MIN);
            }
        }
        return slots;
    }

    private boolean isTaken(OffsetDateTime start, OffsetDateTime end,
                            List<Appointment> taken, List<TimeBlock> dayBlocks) {
        for (Appointment a : taken) {
            OffsetDateTime aStart = a.getStartsAt();
            OffsetDateTime aEnd = aStart.plusMinutes(a.getDurationMin());
            if (start.isBefore(aEnd) && aStart.isBefore(end)) {
                return true;
            }
        }
        for (TimeBlock b : dayBlocks) {
            if (start.isBefore(b.getEndsAt()) && b.getStartsAt().isBefore(end)) {
                return true;
            }
        }
        return false;
    }

    private int resolveDuration(String serviceId) {
        if (serviceId == null || serviceId.isBlank()) {
            return STEP_MIN;
        }
        return services.findById(serviceId).map(s -> s.getDurationMin()).orElse(STEP_MIN);
    }
}
