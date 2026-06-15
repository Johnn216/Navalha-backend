package com.navalha.modules.cash;

import com.navalha.modules.cash.dto.CashSessionDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/cash")
public class CashController {

    private final CashService cashService;

    public CashController(CashService cashService) {
        this.cashService = cashService;
    }

    @PostMapping("/sessions/open")
    public CashSessionDto open(@RequestBody Map<String, Object> body) {
        return cashService.open(body);
    }

    @GetMapping("/sessions/current")
    public CashSessionDto current(@RequestParam(name = "unit_id") String unitId) {
        return cashService.current(unitId);
    }

    @PostMapping("/sessions/{id}/close")
    public CashSessionDto close(@PathVariable String id, @RequestBody(required = false) Map<String, Object> body) {
        return cashService.close(id, body);
    }
}
