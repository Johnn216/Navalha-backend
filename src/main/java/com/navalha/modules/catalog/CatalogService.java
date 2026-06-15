package com.navalha.modules.catalog;

import com.navalha.common.Ids;
import com.navalha.common.api.ApiException;
import com.navalha.common.security.TenantContext;
import com.navalha.modules.catalog.domain.ServiceEntity;
import com.navalha.modules.catalog.dto.ServiceDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

@Service
public class CatalogService {

    private final ServiceRepository repo;

    public CatalogService(ServiceRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public List<ServiceDto> list(String unitId) {
        String tenantId = TenantContext.tenantId();
        List<ServiceEntity> result = unitId != null && !unitId.isBlank()
                ? repo.findByUnitId(unitId)
                : repo.findByTenantId(tenantId);
        return result.stream()
                .filter(s -> tenantId.equals(s.getTenantId()))
                .map(ServiceDto::from)
                .toList();
    }

    @Transactional
    public ServiceDto create(Map<String, Object> body) {
        ServiceEntity s = new ServiceEntity();
        s.setId(Ids.newId("svc"));
        s.setTenantId(TenantContext.tenantId());
        s.setUnitId((String) body.get("unit_id"));
        s.setName((String) body.getOrDefault("name", "Serviço"));
        s.setCategory((String) body.get("category"));
        s.setPriceCents(asInt(body.get("price_cents")));
        s.setDurationMin(asInt(body.get("duration_min")));
        s.setActive(true);
        s.setUpdatedAt(OffsetDateTime.now());
        return ServiceDto.from(repo.save(s));
    }

    @Transactional
    public ServiceDto update(String id, Map<String, Object> patch) {
        ServiceEntity s = load(id);
        if (patch.containsKey("name")) {
            s.setName((String) patch.get("name"));
        }
        if (patch.containsKey("category")) {
            s.setCategory((String) patch.get("category"));
        }
        if (patch.containsKey("price_cents")) {
            s.setPriceCents(asInt(patch.get("price_cents")));
        }
        if (patch.containsKey("duration_min")) {
            s.setDurationMin(asInt(patch.get("duration_min")));
        }
        if (patch.get("active") instanceof Boolean b) {
            s.setActive(b);
        }
        s.setUpdatedAt(OffsetDateTime.now());
        return ServiceDto.from(repo.save(s));
    }

    @Transactional
    public void delete(String id) {
        repo.delete(load(id));
    }

    private ServiceEntity load(String id) {
        return repo.findByIdAndTenantId(id, TenantContext.tenantId())
                .orElseThrow(() -> ApiException.notFound("SERVICO_NAO_ENCONTRADO", "Serviço não encontrado."));
    }

    private int asInt(Object value) {
        return value instanceof Number n ? n.intValue() : 0;
    }
}
