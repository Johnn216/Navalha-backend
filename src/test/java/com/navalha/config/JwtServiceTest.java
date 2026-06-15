package com.navalha.config;

import com.navalha.common.security.AuthPrincipal;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private final JwtService jwt = new JwtService(
            "test-access-secret-which-is-long-enough-32b!!",
            "test-refresh-secret-which-is-long-enough-32!!",
            900, 604800);

    @Test
    void issuesAndParsesAccessToken() {
        AuthPrincipal principal = new AuthPrincipal("user-1", "tenant-1", "OWNER");

        String token = jwt.issueAccessToken(principal);
        AuthPrincipal parsed = jwt.parseAccessToken(token);

        assertThat(parsed).isNotNull();
        assertThat(parsed.userId()).isEqualTo("user-1");
        assertThat(parsed.tenantId()).isEqualTo("tenant-1");
        assertThat(parsed.role()).isEqualTo("OWNER");
    }

    @Test
    void accessTokenIsNotAcceptedAsRefresh() {
        AuthPrincipal principal = new AuthPrincipal("user-1", "tenant-1", "OWNER");

        String accessToken = jwt.issueAccessToken(principal);

        assertThat(jwt.parseRefreshToken(accessToken)).isNull();
    }

    @Test
    void rejectsTamperedToken() {
        assertThat(jwt.parseAccessToken("not-a-real-token")).isNull();
    }
}
