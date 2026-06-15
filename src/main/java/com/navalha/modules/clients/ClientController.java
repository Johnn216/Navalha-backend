package com.navalha.modules.clients;

import com.navalha.common.api.PageResponse;
import com.navalha.modules.appointments.dto.AppointmentDto;
import com.navalha.modules.clients.dto.ClientDto;
import com.navalha.modules.clients.dto.LoyaltyDto;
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
@RequestMapping("/clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping
    public PageResponse<ClientDto> list(
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "segment", required = false) String segment,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "limit", defaultValue = "20") int limit) {
        return clientService.list(q, segment, page, limit);
    }

    @GetMapping("/{id}")
    public ClientDto get(@PathVariable String id) {
        return clientService.get(id);
    }

    @PatchMapping("/{id}")
    public ClientDto update(@PathVariable String id, @RequestBody Map<String, Object> patch) {
        return clientService.update(id, patch);
    }

    @GetMapping("/{id}/history")
    public List<AppointmentDto> history(@PathVariable String id) {
        return clientService.history(id);
    }

    @GetMapping("/{id}/loyalty")
    public LoyaltyDto loyalty(@PathVariable String id) {
        return clientService.loyalty(id);
    }

    @PostMapping("/{id}/loyalty/redeem")
    public LoyaltyDto redeem(@PathVariable String id) {
        return clientService.redeem(id);
    }
}
