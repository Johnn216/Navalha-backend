package com.navalha.modules.auth.provider;

import com.navalha.modules.auth.domain.User;

import java.util.UUID;

/** Credential provider abstraction: local BCrypt or Supabase GoTrue. */
public interface AuthProvider {

    /** Provisions credentials for a new user. */
    CredentialResult register(String email, String rawPassword);

    /** Verifies a login attempt. */
    boolean verify(User user, String rawPassword);

    record CredentialResult(String passwordHash, UUID supabaseAuthId) {
    }
}
