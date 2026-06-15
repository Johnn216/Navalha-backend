package com.navalha.modules.clients;

import com.navalha.common.Ids;
import com.navalha.common.api.ApiException;
import com.navalha.common.api.PageResponse;
import com.navalha.common.security.TenantContext;
import com.navalha.modules.appointments.AppointmentService;
import com.navalha.modules.appointments.dto.AppointmentDto;
import com.navalha.modules.clients.domain.Client;
import com.navalha.modules.clients.domain.LoyaltyCard;
import com.navalha.modules.clients.dto.ClientDto;
import com.navalha.modules.clients.dto.LoyaltyDto;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

@Service
public class ClientService {

    private final ClientRepository clients;
    private final LoyaltyCardRepository loyalty;
    private final AppointmentService appointmentService;

    public ClientService(ClientRepository clients, LoyaltyCardRepository loyalty,
                         AppointmentService appointmentService) {
        this.clients = clients;
        this.loyalty = loyalty;
        this.appointmentService = appointmentService;
    }

    @Transactional(readOnly = true)
    public PageResponse<ClientDto> list(String q, String segment, int page, int limit) {
        var result = clients.search(TenantContext.tenantId(),
                blankToNull(q), blankToNull(segment),
                PageRequest.of(Math.max(page - 1, 0), limit));
        List<ClientDto> data = result.getContent().stream().map(ClientDto::from).toList();
        return PageResponse.of(data, page, limit, result.getTotalElements());
    }

    @Transactional(readOnly = true)
    public ClientDto get(String id) {
        return ClientDto.from(load(id));
    }

    @Transactional
    public ClientDto update(String id, Map<String, Object> patch) {
        Client c = load(id);
        if (patch.containsKey("segment")) {
            c.setSegment((String) patch.get("segment"));
        }
        if (patch.get("blocked") instanceof Boolean b) {
            c.setBlocked(b);
        }
        if (patch.containsKey("notes")) {
            c.setNotes((String) patch.get("notes"));
        }
        if (patch.containsKey("preferred_barber_id")) {
            c.setPreferredBarberId((String) patch.get("preferred_barber_id"));
        }
        if (patch.containsKey("name")) {
            c.setName((String) patch.get("name"));
        }
        if (patch.containsKey("email")) {
            c.setEmail((String) patch.get("email"));
        }
        c.setUpdatedAt(OffsetDateTime.now());
        return ClientDto.from(clients.save(c));
    }

    @Transactional(readOnly = true)
    public List<AppointmentDto> history(String id) {
        load(id);
        return appointmentService.listByClient(TenantContext.tenantId(), id);
    }

    @Transactional
    public LoyaltyDto loyalty(String clientId) {
        load(clientId);
        return LoyaltyDto.from(loadOrCreateCard(clientId));
    }

    @Transactional
    public LoyaltyDto redeem(String clientId) {
        load(clientId);
        LoyaltyCard card = loadOrCreateCard(clientId);
        if (card.getRewardsAvailable() > 0) {
            card.setRewardsAvailable(card.getRewardsAvailable() - 1);
        }
        card.setStamps(0);
        return LoyaltyDto.from(loyalty.save(card));
    }

    private LoyaltyCard loadOrCreateCard(String clientId) {
        return loyalty.findByClientId(clientId).orElseGet(() -> {
            LoyaltyCard card = new LoyaltyCard();
            card.setId(Ids.newId("loyal"));
            card.setTenantId(TenantContext.tenantId());
            card.setClientId(clientId);
            card.setStamps(0);
            card.setTarget(10);
            card.setRewardsAvailable(0);
            return loyalty.save(card);
        });
    }

    private Client load(String id) {
        return clients.findByIdAndTenantId(id, TenantContext.tenantId())
                .orElseThrow(() -> ApiException.notFound("CLIENTE_NAO_ENCONTRADO", "Cliente não encontrado."));
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
