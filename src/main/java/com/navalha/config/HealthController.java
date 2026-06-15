package com.navalha.config;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Health check served at both /health and /api/v1/health (not affected by the path prefix). */
@RestController
public class HealthController {

    @GetMapping({"/health", "/api/v1/health"})
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }
}
