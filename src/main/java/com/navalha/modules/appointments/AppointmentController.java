package com.navalha.modules.appointments;

import com.navalha.common.api.ApiException;
import com.navalha.common.api.PageResponse;
import com.navalha.common.security.TenantContext;
import com.navalha.modules.appointments.dto.AppointmentDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @GetMapping
    public PageResponse<AppointmentDto> list(
            @RequestParam(name = "unit_id") String unitId,
            @RequestParam(name = "date", required = false) String date,
            @RequestParam(name = "barber_id", required = false) String barberId,
            @RequestParam(name = "status", required = false) String status,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "limit", defaultValue = "20") int limit) {
        return appointmentService.list(TenantContext.tenantId(), unitId, date, barberId, status, page, limit);
    }

    @GetMapping("/{id}")
    public AppointmentDto get(@PathVariable String id) {
        return appointmentService.get(TenantContext.tenantId(), id);
    }

    @GetMapping("/{id}/risk")
    public Map<String, Object> risk(@PathVariable String id) {
        return appointmentService.risk(TenantContext.tenantId(), id);
    }

    @PostMapping
    @SuppressWarnings("unchecked")
    public AppointmentDto create(@RequestBody Map<String, Object> body) {
        String unitId = (String) body.get("unit_id");
        String barberId = (String) body.get("barber_id");
        String startsAt = (String) body.get("starts_at");
        String source = (String) body.get("source");
        Map<String, Object> client = (Map<String, Object>) body.get("client");
        List<String> serviceIds = (List<String>) body.getOrDefault("service_ids", List.of());
        if (unitId == null || barberId == null || startsAt == null || serviceIds.isEmpty()) {
            throw ApiException.badRequest("DADOS_INCOMPLETOS",
                    "unit_id, barber_id, starts_at e service_ids são obrigatórios.");
        }
        return appointmentService.create(TenantContext.tenantId(), unitId, client, barberId,
                serviceIds, startsAt, source);
    }

    @PatchMapping("/{id}/status")
    public AppointmentDto updateStatus(@PathVariable String id, @RequestBody Map<String, Object> body) {
        return appointmentService.updateStatus(TenantContext.tenantId(), id, (String) body.get("status"));
    }

    @PostMapping("/{id}/confirm")
    public AppointmentDto confirm(@PathVariable String id) {
        return appointmentService.confirm(TenantContext.tenantId(), id);
    }

    @PostMapping("/{id}/cancel")
    public AppointmentDto cancel(@PathVariable String id) {
        return appointmentService.cancel(TenantContext.tenantId(), id);
    }
}
