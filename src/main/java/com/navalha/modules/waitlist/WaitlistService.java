package com.navalha.modules.waitlist;

import com.navalha.common.Ids;
import com.navalha.common.api.ApiException;
import com.navalha.common.security.TenantContext;
import com.navalha.modules.catalog.ServiceRepository;
import com.navalha.modules.clients.ClientRepository;
import com.navalha.modules.clients.domain.Client;
import com.navalha.modules.waitlist.domain.WaitlistEntry;
import com.navalha.modules.waitlist.dto.WaitlistItemDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

@Service
public class WaitlistService {

    private final WaitlistRepository waitlist;
    private final ClientRepository clients;
    private final ServiceRepository services;

    public WaitlistService(WaitlistRepository waitlist, ClientRepository clients, ServiceRepository services) {
        this.waitlist = waitlist;
        this.clients = clients;
        this.services = services;
    }

    @Transactional(readOnly = true)
    public List<WaitlistItemDto> list(String unitId) {
        return waitlist.findByUnitIdOrderByCreatedAtAsc(unitId).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    @SuppressWarnings("unchecked")
    public Map<String, Object> add(Map<String, Object> body) {
        String tenantId = TenantContext.tenantId();
        Map<String, Object> clientInfo = (Map<String, Object>) body.get("client");
        Client client = upsertClient(tenantId, clientInfo);

        WaitlistEntry e = new WaitlistEntry();
        e.setId(Ids.newId("wait"));
        e.setTenantId(tenantId);
        e.setUnitId((String) body.get("unit_id"));
        e.setClientId(client.getId());
        e.setServiceId((String) body.get("service_id"));
        e.setPreferredBarberId((String) body.get("preferred_barber_id"));
        e.setStatus("WAITING");
        waitlist.save(e);
        return Map.of("ok", true);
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

    private WaitlistItemDto toDto(WaitlistEntry e) {
        String clientName = clients.findById(e.getClientId()).map(Client::getName).orElse(null);
        String serviceName = e.getServiceId() == null ? null
                : services.findById(e.getServiceId()).map(s -> s.getName()).orElse(null);
        return new WaitlistItemDto(
                e.getId(), e.getClientId(), clientName, e.getServiceId(), serviceName,
                e.getPreferredBarberId(), e.getCreatedAt() != null ? e.getCreatedAt().toString() : null);
    }
}
