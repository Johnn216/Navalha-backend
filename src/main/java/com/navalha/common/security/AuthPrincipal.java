package com.navalha.common.security;

/** Authenticated identity extracted from the Navalha JWT. */
public record AuthPrincipal(String userId, String tenantId, String role) {
}
