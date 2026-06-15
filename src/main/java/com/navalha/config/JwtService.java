package com.navalha.config;

import com.navalha.common.security.AuthPrincipal;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

/** Issues and validates Navalha access/refresh tokens consumed by the frontend. */
@Service
public class JwtService {

    private static final String CLAIM_TENANT = "tenant_id";
    private static final String CLAIM_ROLE = "role";
    private static final String CLAIM_TYPE = "type";
    private static final String CLAIM_USER = "user_id";

    private final SecretKey accessKey;
    private final SecretKey refreshKey;
    private final long accessTtl;
    private final long refreshTtl;

    public JwtService(
            @Value("${navalha.jwt.secret}") String secret,
            @Value("${navalha.jwt.refresh-secret}") String refreshSecret,
            @Value("${navalha.jwt.access-ttl-seconds}") long accessTtl,
            @Value("${navalha.jwt.refresh-ttl-seconds}") long refreshTtl) {
        this.accessKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.refreshKey = Keys.hmacShaKeyFor(refreshSecret.getBytes(StandardCharsets.UTF_8));
        this.accessTtl = accessTtl;
        this.refreshTtl = refreshTtl;
    }

    public String issueAccessToken(AuthPrincipal p) {
        return build(p, "access", accessKey, accessTtl);
    }

    public String issueRefreshToken(AuthPrincipal p) {
        return build(p, "refresh", refreshKey, refreshTtl);
    }

    private String build(AuthPrincipal p, String type, SecretKey key, long ttlSeconds) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(p.userId())
                .claim(CLAIM_USER, p.userId())
                .claim(CLAIM_TENANT, p.tenantId())
                .claim(CLAIM_ROLE, p.role())
                .claim(CLAIM_TYPE, type)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(ttlSeconds)))
                .signWith(key)
                .compact();
    }

    public AuthPrincipal parseAccessToken(String token) {
        return parse(token, accessKey, "access");
    }

    public AuthPrincipal parseRefreshToken(String token) {
        return parse(token, refreshKey, "refresh");
    }

    private AuthPrincipal parse(String token, SecretKey key, String expectedType) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            if (!expectedType.equals(claims.get(CLAIM_TYPE, String.class))) {
                return null;
            }
            return new AuthPrincipal(
                    claims.get(CLAIM_USER, String.class),
                    claims.get(CLAIM_TENANT, String.class),
                    claims.get(CLAIM_ROLE, String.class));
        } catch (JwtException | IllegalArgumentException ex) {
            return null;
        }
    }
}
