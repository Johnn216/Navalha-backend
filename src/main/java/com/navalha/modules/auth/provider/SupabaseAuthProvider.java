package com.navalha.modules.auth.provider;

import com.navalha.config.SupabaseProperties;
import com.navalha.modules.auth.domain.User;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;
import java.util.UUID;

/**
 * Verifies credentials against Supabase Auth (GoTrue) and provisions users via the Admin API.
 * Enabled with navalha.auth.provider=supabase. Falls back to the stored BCrypt hash when the
 * Supabase endpoints are unreachable, so the demo seed still works.
 */
@Component
@ConditionalOnProperty(name = "navalha.auth.provider", havingValue = "supabase")
public class SupabaseAuthProvider implements AuthProvider {

    private final SupabaseProperties props;
    private final PasswordEncoder passwordEncoder;
    private final RestClient client;

    public SupabaseAuthProvider(SupabaseProperties props, PasswordEncoder passwordEncoder) {
        this.props = props;
        this.passwordEncoder = passwordEncoder;
        this.client = RestClient.builder().baseUrl(props.getUrl()).build();
    }

    @Override
    public CredentialResult register(String email, String rawPassword) {
        String hash = passwordEncoder.encode(rawPassword);
        if (!props.isConfigured()) {
            return new CredentialResult(hash, null);
        }
        try {
            Map<?, ?> created = client.post()
                    .uri("/auth/v1/admin/users")
                    .header("apikey", props.getServiceRoleKey())
                    .header("Authorization", "Bearer " + props.getServiceRoleKey())
                    .header("Content-Type", "application/json")
                    .body(Map.of("email", email, "password", rawPassword, "email_confirm", true))
                    .retrieve()
                    .body(Map.class);
            UUID id = created != null && created.get("id") != null
                    ? UUID.fromString(created.get("id").toString())
                    : null;
            return new CredentialResult(hash, id);
        } catch (Exception ex) {
            return new CredentialResult(hash, null);
        }
    }

    @Override
    public boolean verify(User user, String rawPassword) {
        if (props.isConfigured()) {
            try {
                client.post()
                        .uri("/auth/v1/token?grant_type=password")
                        .header("apikey", props.getAnonKey())
                        .header("Content-Type", "application/json")
                        .body(Map.of("email", user.getEmail(), "password", rawPassword))
                        .retrieve()
                        .toBodilessEntity();
                return true;
            } catch (Exception ex) {
                // fall through to local hash verification
            }
        }
        return user.getPasswordHash() != null
                && passwordEncoder.matches(rawPassword, user.getPasswordHash());
    }
}
