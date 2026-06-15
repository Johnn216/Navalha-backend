package com.navalha.modules.team;

import com.navalha.modules.team.dto.BarberDto;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/barbers")
public class BarberController {

    private final TeamService teamService;

    public BarberController(TeamService teamService) {
        this.teamService = teamService;
    }

    @GetMapping
    public List<BarberDto> list(@RequestParam(name = "unit_id", required = false) String unitId) {
        return teamService.list(unitId);
    }

    @GetMapping("/{id}")
    public BarberDto get(@PathVariable String id) {
        return teamService.get(id);
    }

    @PostMapping("/{id}/shifts")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER','RECEPTION')")
    public Map<String, Object> addShift(@PathVariable String id, @RequestBody Map<String, Object> body) {
        return teamService.addShift(id, body);
    }

    @PostMapping("/{id}/blocks")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER','RECEPTION','BARBER')")
    public Map<String, Object> addBlock(@PathVariable String id, @RequestBody Map<String, Object> body) {
        return teamService.addBlock(id, body);
    }

    @DeleteMapping("/{id}/blocks/{blockId}")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER','RECEPTION','BARBER')")
    public ResponseEntity<Void> deleteBlock(@PathVariable String id, @PathVariable String blockId) {
        teamService.deleteBlock(id, blockId);
        return ResponseEntity.noContent().build();
    }
}
