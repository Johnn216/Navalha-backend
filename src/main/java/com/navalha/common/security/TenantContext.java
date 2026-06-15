package com.navalha.common.security;

import com.navalha.common.api.ApiException;
import org.springframework.security.core.context.SecurityContextHolder;

/** Convenience accessor for the current request's authenticated principal. */
public final class TenantContext {

    private TenantContext() {
    }

    public static AuthPrincipal currentOrNull() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof AuthPrincipal p) {
            return p;
        }
        return null;
    }

    public static AuthPrincipal current() {
        AuthPrincipal p = currentOrNull();
        if (p == null) {
            throw ApiException.unauthorized("NAO_AUTENTICADO", "Requisição não autenticada.");
        }
        return p;
    }

    public static String tenantId() {
        return current().tenantId();
    }

    public static String userId() {
        return current().userId();
    }

    public static String role() {
        return current().role();
    }
}
