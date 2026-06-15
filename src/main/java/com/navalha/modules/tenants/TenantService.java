package com.navalha.modules.tenants;

import com.navalha.common.Ids;
import com.navalha.common.api.ApiException;
import com.navalha.common.security.TenantContext;
import com.navalha.modules.tenants.domain.Tenant;
import com.navalha.modules.tenants.domain.Unit;
import com.navalha.modules.tenants.dto.TenantDto;
import com.navalha.modules.tenants.dto.UnitDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

@Service
public class TenantService {

    private final TenantRepository tenants;
    private final UnitRepository units;

    public TenantService(TenantRepository tenants, UnitRepository units) {
        this.tenants = tenants;
        this.units = units;
    }

    @Transactional(readOnly = true)
    public TenantDto currentTenant() {
        return TenantDto.from(loadTenant());
    }

    @Transactional
    public TenantDto updateTenant(Map<String, Object> patch) {
        Tenant tenant = loadTenant();
        if (patch.containsKey("name")) {
            tenant.setName((String) patch.get("name"));
        }
        if (patch.containsKey("theme")) {
            tenant.setTheme((String) patch.get("theme"));
        }
        tenant.setUpdatedAt(OffsetDateTime.now());
        return TenantDto.from(tenants.save(tenant));
    }

    @Transactional(readOnly = true)
    public List<UnitDto> listUnits() {
        return units.findByTenantId(TenantContext.tenantId()).stream().map(UnitDto::from).toList();
    }

    @Transactional
    public UnitDto createUnit(Map<String, Object> body) {
        String tenantId = TenantContext.tenantId();
        Unit unit = new Unit();
        unit.setId(Ids.newId("unit"));
        unit.setTenantId(tenantId);
        unit.setName((String) body.getOrDefault("name", "Nova unidade"));
        unit.setSlug(uniqueSlug((String) body.getOrDefault("slug", (String) body.getOrDefault("name", "unidade"))));
        unit.setAddress((String) body.get("address"));
        unit.setCity((String) body.get("city"));
        unit.setState((String) body.get("state"));
        if (body.get("public_booking_enabled") instanceof Boolean b) {
            unit.setPublicBookingEnabled(b);
        }
        unit.setUpdatedAt(OffsetDateTime.now());
        return UnitDto.from(units.save(unit));
    }

    @Transactional
    @SuppressWarnings("unchecked")
    public UnitDto updateUnit(String id, Map<String, Object> patch) {
        Unit unit = units.findByIdAndTenantId(id, TenantContext.tenantId())
                .orElseThrow(() -> ApiException.notFound("UNIDADE_NAO_ENCONTRADA", "Unidade não encontrada."));
        if (patch.containsKey("name")) {
            unit.setName((String) patch.get("name"));
        }
        if (patch.containsKey("address")) {
            unit.setAddress((String) patch.get("address"));
        }
        if (patch.containsKey("city")) {
            unit.setCity((String) patch.get("city"));
        }
        if (patch.containsKey("state")) {
            unit.setState((String) patch.get("state"));
        }
        if (patch.get("public_booking_enabled") instanceof Boolean b) {
            unit.setPublicBookingEnabled(b);
        }
        if (patch.get("opening_hours") instanceof Map<?, ?> oh) {
            unit.setOpeningHours((Map<String, Object>) oh);
        }
        unit.setUpdatedAt(OffsetDateTime.now());
        return UnitDto.from(units.save(unit));
    }

    private Tenant loadTenant() {
        return tenants.findById(TenantContext.tenantId())
                .orElseThrow(() -> ApiException.notFound("TENANT_NAO_ENCONTRADO", "Conta não encontrada."));
    }

    private String uniqueSlug(String name) {
        String base = name.toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
        if (base.isBlank()) {
            base = "unidade";
        }
        String slug = base;
        int i = 1;
        while (units.findBySlug(slug).isPresent()) {
            slug = base + "-" + (++i);
        }
        return slug;
    }
}
