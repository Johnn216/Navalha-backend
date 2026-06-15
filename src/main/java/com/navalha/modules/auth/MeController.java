package com.navalha.modules.auth;

import com.navalha.common.security.TenantContext;
import com.navalha.modules.auth.dto.AuthDtos.MeResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MeController {

    private final AuthService authService;

    public MeController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/me")
    public MeResponse me() {
        return authService.me(TenantContext.userId());
    }
}
