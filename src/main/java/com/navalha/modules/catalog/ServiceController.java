package com.navalha.modules.catalog;

import com.navalha.modules.catalog.dto.ServiceDto;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/services")
public class ServiceController {

    private final CatalogService catalogService;

    public ServiceController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping
    public List<ServiceDto> list(@RequestParam(name = "unit_id", required = false) String unitId) {
        return catalogService.list(unitId);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('OWNER','MANAGER','RECEPTION')")
    public ServiceDto create(@RequestBody Map<String, Object> body) {
        return catalogService.create(body);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER','RECEPTION')")
    public ServiceDto update(@PathVariable String id, @RequestBody Map<String, Object> patch) {
        return catalogService.update(id, patch);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        catalogService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
