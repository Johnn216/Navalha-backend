package com.navalha.modules.auth.provider;

import com.navalha.modules.auth.domain.User;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Default provider: stores and verifies BCrypt hashes in the users table (works offline). */
@Component
@ConditionalOnProperty(name = "navalha.auth.provider", havingValue = "local", matchIfMissing = true)
public class LocalAuthProvider implements AuthProvider {

    private final PasswordEncoder passwordEncoder;

    public LocalAuthProvider(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public CredentialResult register(String email, String rawPassword) {
        return new CredentialResult(passwordEncoder.encode(rawPassword), null);
    }

    @Override
    public boolean verify(User user, String rawPassword) {
        return user.getPasswordHash() != null
                && passwordEncoder.matches(rawPassword, user.getPasswordHash());
    }
}
