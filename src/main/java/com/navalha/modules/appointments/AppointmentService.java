package com.navalha.modules.appointments;

import com.navalha.common.Ids;
import com.navalha.common.api.ApiException;
import com.navalha.common.api.PageResponse;
import com.navalha.modules.appointments.domain.Appointment;
import com.navalha.modules.appointments.domain.AppointmentItem;
import com.navalha.modules.appointments.dto.AppointmentDto;
import com.navalha.modules.catalog.ServiceRepository;
import com.navalha.modules.catalog.domain.ServiceEntity;
import com.navalha.modules.clients.ClientRepository;
import com.navalha.modules.clients.domain.Client;
import com.navalha.modules.clients.dto.ClientDto;
import com.navalha.modules.team.BarberProfileRepository;
import com.navalha.modules.team.dto.BarberDto;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class AppointmentService {

    private static final ZoneId SP = ZoneId.of("America/Sao_Paulo");
    private static final Set<String> VALID_STATUS = Set.of(
            "PENDING", "CONFIRMED", "IN_SERVICE", "DONE", "PAID",
            "NO_SHOW", "CANCELED", "WAITLIST", "OVERBOOK");

    private final AppointmentRepository appointments;
    private final AppointmentItemRepository items;
    private final ClientRepository clients;
    private final BarberProfileRepository barbers;
    private final ServiceRepository services;

    public AppointmentService(AppointmentRepository appointments, AppointmentItemRepository items,
                              ClientRepository clients, BarberProfileRepository barbers,
                              ServiceRepository services) {
        this.appointments = appointments;
        this.items = items;
        this.clients = clients;
        this.barbers = barbers;
        this.services = services;
    }

    @Transactional(readOnly = true)
    public PageResponse<AppointmentDto> list(String tenantId, String unitId, String date,
                                             String barberId, String status, int page, int limit) {
        OffsetDateTime from = null;
        OffsetDateTime to = null;
        if (date != null && !date.isBlank()) {
            LocalDate d = LocalDate.parse(date);
            from = d.atStartOfDay(SP).toOffsetDateTime();
            to = from.plusDays(1);
        }
        var pageable = PageRequest.of(Math.max(page - 1, 0), limit);
        var barber = blankToNull(barberId);
        var statusFilter = blankToNull(status);
        var result = from != null
                ? appointments.searchWithDate(tenantId, unitId, barber, statusFilter, from, to, pageable)
                : appointments.search(tenantId, unitId, barber, statusFilter, from, to, pageable);
        List<AppointmentDto> data = result.getContent().stream().map(this::toDto).toList();
        return PageResponse.of(data, page, limit, result.getTotalElements());
    }

    @Transactional(readOnly = true)
    public AppointmentDto get(String tenantId, String id) {
        return toDto(load(tenantId, id));
    }

    @Transactional(readOnly = true)
    public List<AppointmentDto> listByClient(String tenantId, String clientId) {
        return appointments.findByClientIdOrderByStartsAtDesc(clientId).stream()
                .filter(a -> tenantId.equals(a.getTenantId()))
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Object> risk(String tenantId, String id) {
        Appointment a = load(tenantId, id);
        double risk = a.getNoShowRisk() != null ? a.getNoShowRisk().doubleValue() : 0.0;
        List<String> signals = new java.util.ArrayList<>();
        if (risk >= 0.5) {
            signals.add("Histórico de faltas");
        }
        if ("WHATSAPP".equals(a.getSource())) {
            signals.add("Origem WhatsApp sem confirmação");
        }
        return Map.of("no_show_risk", risk, "signals", signals);
    }

    @Transactional
    public AppointmentDto create(String tenantId, String unitId, Map<String, Object> clientInfo,
                                 String barberId, List<String> serviceIds, String startsAt, String source) {
        Client client = upsertClient(tenantId, clientInfo);

        int totalCents = 0;
        int durationMin = 0;
        for (String sid : serviceIds) {
            ServiceEntity svc = services.findById(sid)
                    .orElseThrow(() -> ApiException.badRequest("SERVICO_INVALIDO", "Serviço inexistente: " + sid));
            totalCents += svc.getPriceCents();
            durationMin += svc.getDurationMin();
        }
        if (durationMin == 0) {
            durationMin = 30;
        }

        Appointment a = new Appointment();
        a.setId(Ids.newId("apt"));
        a.setTenantId(tenantId);
        a.setUnitId(unitId);
        a.setCode(nextCode(unitId));
        a.setClientId(client.getId());
        a.setBarberId(barberId);
        a.setStartsAt(OffsetDateTime.parse(startsAt));
        a.setDurationMin(durationMin);
        a.setStatus("PENDING");
        a.setTotalCents(totalCents);
        a.setSource(source != null ? source : "RECEPTION");
        a.setUpdatedAt(OffsetDateTime.now());
        appointments.save(a);

        for (String sid : serviceIds) {
            ServiceEntity svc = services.findById(sid).orElseThrow();
            AppointmentItem item = new AppointmentItem();
            item.setId(Ids.newId("item"));
            item.setAppointmentId(a.getId());
            item.setServiceId(sid);
            item.setPriceCents(svc.getPriceCents());
            item.setDurationMin(svc.getDurationMin());
            items.save(item);
        }
        return toDto(a);
    }

    @Transactional
    public AppointmentDto updateStatus(String tenantId, String id, String status) {
        if (status == null || !VALID_STATUS.contains(status)) {
            throw ApiException.badRequest("STATUS_INVALIDO", "Status de agendamento inválido.");
        }
        Appointment a = load(tenantId, id);
        a.setStatus(status);
        a.setUpdatedAt(OffsetDateTime.now());
        return toDto(appointments.save(a));
    }

    @Transactional
    public AppointmentDto confirm(String tenantId, String id) {
        return updateStatus(tenantId, id, "CONFIRMED");
    }

    @Transactional
    public AppointmentDto cancel(String tenantId, String id) {
        return updateStatus(tenantId, id, "CANCELED");
    }

    private Client upsertClient(String tenantId, Map<String, Object> info) {
        String phone = info != null ? (String) info.get("phone") : null;
        String name = info != null ? (String) info.get("name") : null;
        if (phone == null || phone.isBlank()) {
            throw ApiException.badRequest("TELEFONE_OBRIGATORIO", "Telefone do cliente é obrigatório.");
        }
        return clients.findByTenantIdAndPhone(tenantId, phone).orElseGet(() -> {
            Client c = new Client();
            c.setId(Ids.newId("client"));
            c.setTenantId(tenantId);
            c.setName(name != null ? name : phone);
            c.setPhone(phone);
            c.setSegment("NORMAL");
            c.setUpdatedAt(OffsetDateTime.now());
            return clients.save(c);
        });
    }

    private String nextCode(String unitId) {
        int max = appointments.findByUnitId(unitId).stream()
                .map(Appointment::getCode)
                .filter(c -> c != null && c.startsWith("#"))
                .map(c -> {
                    try {
                        return Integer.parseInt(c.substring(1));
                    } catch (NumberFormatException ex) {
                        return 0;
                    }
                })
                .max(Integer::compareTo)
                .orElse(0);
        return String.format("#%04d", max + 1);
    }

    private Appointment load(String tenantId, String id) {
        return appointments.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> ApiException.notFound("AGENDAMENTO_NAO_ENCONTRADO", "Agendamento não encontrado."));
    }

    private AppointmentDto toDto(Appointment a) {
        List<String> serviceIds = items.findByAppointmentId(a.getId()).stream()
                .map(AppointmentItem::getServiceId).toList();
        ClientDto client = clients.findById(a.getClientId()).map(ClientDto::from).orElse(null);
        BarberDto barber = barbers.findById(a.getBarberId()).map(BarberDto::from).orElse(null);
        return AppointmentDto.of(a, serviceIds, client, barber);
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
