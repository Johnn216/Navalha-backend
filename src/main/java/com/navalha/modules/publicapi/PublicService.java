package com.navalha.modules.publicapi;

import com.navalha.common.api.ApiException;
import com.navalha.common.api.PageResponse;
import com.navalha.modules.appointments.AppointmentService;
import com.navalha.modules.appointments.dto.AppointmentDto;
import com.navalha.modules.catalog.ServiceRepository;
import com.navalha.modules.catalog.dto.ServiceDto;
import com.navalha.modules.publicapi.dto.PublicUnitDto;
import com.navalha.modules.team.BarberProfileRepository;
import com.navalha.modules.team.domain.BarberProfile;
import com.navalha.modules.team.dto.BarberDto;
import com.navalha.modules.tenants.UnitRepository;
import com.navalha.modules.tenants.domain.Unit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

@Service
public class PublicService {

    private static final BigDecimal DEFAULT_RATING = new BigDecimal("4.8");

    private final UnitRepository units;
    private final BarberProfileRepository barbers;
    private final ServiceRepository services;
    private final AppointmentService appointmentService;

    public PublicService(UnitRepository units, BarberProfileRepository barbers,
                         ServiceRepository services, AppointmentService appointmentService) {
        this.units = units;
        this.barbers = barbers;
        this.services = services;
        this.appointmentService = appointmentService;
    }

    @Transactional(readOnly = true)
    public PublicUnitDto profileBySlug(String slug) {
        Unit unit = units.findBySlug(slug)
                .orElseThrow(() -> ApiException.notFound("UNIDADE_NAO_ENCONTRADA", "Unidade não encontrada."));
        return toProfile(unit);
    }

    @Transactional(readOnly = true)
    public BarberDto barberBySlug(String slug) {
        return barbers.findByPublicSlug(slug).map(BarberDto::from)
                .orElseThrow(() -> ApiException.notFound("BARBEIRO_NAO_ENCONTRADO", "Barbeiro não encontrado."));
    }

    @Transactional(readOnly = true)
    public PageResponse<PublicUnitDto> marketplace(String city, String q, int page, int limit) {
        List<PublicUnitDto> all = units.findByPublicBookingEnabledTrue().stream()
                .filter(u -> city == null || city.isBlank()
                        || (u.getCity() != null && u.getCity().equalsIgnoreCase(city)))
                .filter(u -> q == null || q.isBlank()
                        || (u.getName() != null && u.getName().toLowerCase().contains(q.toLowerCase())))
                .map(this::toProfile)
                .toList();
        int from = Math.min((page - 1) * limit, all.size());
        int to = Math.min(from + limit, all.size());
        return PageResponse.of(all.subList(from, to), page, limit, all.size());
    }

    @Transactional
    @SuppressWarnings("unchecked")
    public AppointmentDto book(String slug, Map<String, Object> body) {
        Unit unit = units.findBySlug(slug)
                .orElseThrow(() -> ApiException.notFound("UNIDADE_NAO_ENCONTRADA", "Unidade não encontrada."));
        Map<String, Object> client = (Map<String, Object>) body.get("client");
        String barberId = (String) body.get("barber_id");
        String startsAt = (String) body.get("starts_at");
        List<String> serviceIds = (List<String>) body.getOrDefault("service_ids", List.of());
        if (barberId == null || startsAt == null || serviceIds.isEmpty()) {
            throw ApiException.badRequest("DADOS_INCOMPLETOS",
                    "barber_id, starts_at e service_ids são obrigatórios.");
        }
        return appointmentService.create(unit.getTenantId(), unit.getId(), client, barberId,
                serviceIds, startsAt, "PUBLIC_LINK");
    }

    private PublicUnitDto toProfile(Unit unit) {
        List<BarberProfile> unitBarbers = barbers.findByUnitId(unit.getId());
        List<BarberDto> barberDtos = unitBarbers.stream().map(BarberDto::from).toList();
        List<ServiceDto> serviceDtos = services.findByUnitId(unit.getId()).stream()
                .map(ServiceDto::from).toList();
        BigDecimal rating = unitBarbers.isEmpty()
                ? DEFAULT_RATING
                : unitBarbers.stream()
                    .map(BarberProfile::getRatingAvg)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(BigDecimal.valueOf(unitBarbers.size()), 1, RoundingMode.HALF_UP);
        return new PublicUnitDto(unit.getId(), unit.getName(), unit.getSlug(), unit.getCity(),
                rating, barberDtos, serviceDtos);
    }
}
