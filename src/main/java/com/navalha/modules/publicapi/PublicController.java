package com.navalha.modules.publicapi;

import com.navalha.common.api.PageResponse;
import com.navalha.modules.appointments.AvailabilityService;
import com.navalha.modules.appointments.dto.AppointmentDto;
import com.navalha.modules.appointments.dto.SlotDto;
import com.navalha.modules.publicapi.dto.PublicUnitDto;
import com.navalha.modules.team.dto.BarberDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/public")
public class PublicController {

    private static final ZoneId SP = ZoneId.of("America/Sao_Paulo");

    private final PublicService publicService;
    private final AvailabilityService availabilityService;

    public PublicController(PublicService publicService, AvailabilityService availabilityService) {
        this.publicService = publicService;
        this.availabilityService = availabilityService;
    }

    @GetMapping("/u/{slug}")
    public PublicUnitDto profile(@PathVariable String slug) {
        return publicService.profileBySlug(slug);
    }

    @GetMapping("/u/{slug}/availability")
    public List<SlotDto> availability(
            @PathVariable String slug,
            @RequestParam(name = "barber_id", required = false) String barberId,
            @RequestParam(name = "service_id", required = false) String serviceId,
            @RequestParam(name = "date", required = false) String date) {
        LocalDate d = date != null && !date.isBlank() ? LocalDate.parse(date) : LocalDate.now(SP);
        return availabilityService.slots(barberId, serviceId, d);
    }

    @PostMapping("/u/{slug}/book")
    public AppointmentDto book(@PathVariable String slug, @RequestBody Map<String, Object> body) {
        return publicService.book(slug, body);
    }

    @GetMapping("/b/{barberSlug}")
    public BarberDto barber(@PathVariable String barberSlug) {
        return publicService.barberBySlug(barberSlug);
    }

    @GetMapping("/marketplace")
    public PageResponse<PublicUnitDto> marketplace(
            @RequestParam(name = "city", required = false) String city,
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "limit", defaultValue = "20") int limit) {
        return publicService.marketplace(city, q, page, limit);
    }
}
