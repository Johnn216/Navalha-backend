package com.navalha.modules.appointments;

import com.navalha.modules.appointments.dto.SlotDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@RestController
public class AvailabilityController {

    private static final ZoneId SP = ZoneId.of("America/Sao_Paulo");

    private final AvailabilityService availabilityService;

    public AvailabilityController(AvailabilityService availabilityService) {
        this.availabilityService = availabilityService;
    }

    @GetMapping("/availability")
    public List<SlotDto> availability(
            @RequestParam(name = "unit_id", required = false) String unitId,
            @RequestParam(name = "barber_id", required = false) String barberId,
            @RequestParam(name = "service_id", required = false) String serviceId,
            @RequestParam(name = "date", required = false) String date) {
        LocalDate d = date != null && !date.isBlank() ? LocalDate.parse(date) : LocalDate.now(SP);
        return availabilityService.slots(barberId, serviceId, d);
    }
}
