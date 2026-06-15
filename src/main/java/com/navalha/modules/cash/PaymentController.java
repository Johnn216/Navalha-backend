package com.navalha.modules.cash;

import com.navalha.modules.cash.dto.PaymentDto;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final CashService cashService;

    public PaymentController(CashService cashService) {
        this.cashService = cashService;
    }

    @PostMapping
    public PaymentDto create(@RequestBody Map<String, Object> body) {
        return cashService.createPayment(body);
    }

    @PostMapping("/pix/intent")
    public Map<String, Object> pixIntent(@RequestBody Map<String, Object> body) {
        return cashService.pixIntent(body);
    }
}
