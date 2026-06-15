package com.navalha.modules.tenants;

import com.navalha.modules.tenants.dto.TenantDto;
import com.navalha.modules.tenants.dto.UnitDto;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class TenantController {

    private final TenantService tenantService;

    public TenantController(TenantService tenantService) {
        this.tenantService = tenantService;
    }

    @GetMapping("/tenant")
    public TenantDto tenant() {
        return tenantService.currentTenant();
    }

    @PatchMapping("/tenant")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public TenantDto updateTenant(@RequestBody Map<String, Object> patch) {
        return tenantService.updateTenant(patch);
    }

    @GetMapping("/units")
    public List<UnitDto> units() {
        return tenantService.listUnits();
    }

    @PostMapping("/units")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public UnitDto createUnit(@RequestBody Map<String, Object> body) {
        return tenantService.createUnit(body);
    }

    @PatchMapping("/units/{id}")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public UnitDto updateUnit(@PathVariable String id, @RequestBody Map<String, Object> patch) {
        return tenantService.updateUnit(id, patch);
    }
}
