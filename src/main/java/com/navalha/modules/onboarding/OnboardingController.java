package com.navalha.modules.onboarding;

import com.navalha.common.security.TenantContext;
import com.navalha.modules.onboarding.dto.OnboardingDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/onboarding")
public class OnboardingController {

    private final OnboardingService onboardingService;

    public OnboardingController(OnboardingService onboardingService) {
        this.onboardingService = onboardingService;
    }

    @GetMapping
    public OnboardingDto get() {
        return OnboardingDto.from(onboardingService.get(TenantContext.tenantId()));
    }

    @PatchMapping("/steps/{n}")
    public Map<String, Object> completeStep(@PathVariable int n, @RequestBody(required = false) Map<String, Object> body) {
        onboardingService.completeStep(TenantContext.tenantId(), n);
        return Map.of("ok", true);
    }

    @PostMapping("/publish")
    public Map<String, Object> publish() {
        onboardingService.publish(TenantContext.tenantId());
        return Map.of("ok", true);
    }
}
