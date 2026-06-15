package com.navalha.modules.auth;

import com.navalha.common.Ids;
import com.navalha.common.api.ApiException;
import com.navalha.common.security.AuthPrincipal;
import com.navalha.config.JwtService;
import com.navalha.modules.auth.domain.User;
import com.navalha.modules.auth.dto.AuthDtos.MeResponse;
import com.navalha.modules.auth.dto.AuthDtos.SignupRequest;
import com.navalha.modules.auth.dto.AuthDtos.TokenResponse;
import com.navalha.modules.auth.dto.UserDto;
import com.navalha.modules.auth.provider.AuthProvider;
import com.navalha.modules.onboarding.OnboardingService;
import com.navalha.modules.tenants.UnitMembershipRepository;
import com.navalha.modules.tenants.UnitRepository;
import com.navalha.modules.tenants.TenantRepository;
import com.navalha.modules.tenants.domain.Tenant;
import com.navalha.modules.tenants.domain.Unit;
import com.navalha.modules.tenants.dto.UnitDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
public class AuthService {

    private final UserRepository users;
    private final TenantRepository tenants;
    private final UnitRepository units;
    private final UnitMembershipRepository memberships;
    private final OnboardingService onboarding;
    private final AuthProvider authProvider;
    private final JwtService jwt;

    public AuthService(UserRepository users, TenantRepository tenants, UnitRepository units,
                       UnitMembershipRepository memberships, OnboardingService onboarding,
                       AuthProvider authProvider, JwtService jwt) {
        this.users = users;
        this.tenants = tenants;
        this.units = units;
        this.memberships = memberships;
        this.onboarding = onboarding;
        this.authProvider = authProvider;
        this.jwt = jwt;
    }

    @Transactional
    public TokenResponse signup(SignupRequest req) {
        if (users.existsByEmail(req.email())) {
            throw ApiException.conflict("EMAIL_EM_USO", "Já existe uma conta com este e-mail.");
        }

        Tenant tenant = new Tenant();
        tenant.setId(Ids.newId("tenant"));
        tenant.setName(req.name());
        tenant.setStatus("TRIALING");
        tenant.setTrialEndsAt(OffsetDateTime.now().plusDays(14));
        tenant.setUpdatedAt(OffsetDateTime.now());
        tenants.save(tenant);

        Unit unit = new Unit();
        unit.setId(Ids.newId("unit"));
        unit.setTenantId(tenant.getId());
        unit.setName(req.name());
        unit.setSlug(uniqueSlug(req.name()));
        unit.setUpdatedAt(OffsetDateTime.now());
        units.save(unit);

        AuthProvider.CredentialResult cred = authProvider.register(req.email(), req.password());
        User user = new User();
        user.setId(Ids.newId("user"));
        user.setTenantId(tenant.getId());
        user.setName(req.name());
        user.setEmail(req.email());
        user.setPhone(req.phone());
        user.setRole("OWNER");
        user.setPasswordHash(cred.passwordHash());
        user.setSupabaseAuthId(cred.supabaseAuthId());
        user.setUpdatedAt(OffsetDateTime.now());
        users.save(user);

        onboarding.createDefault(tenant.getId());

        return tokensFor(user);
    }

    @Transactional(readOnly = true)
    public TokenResponse login(String email, String password) {
        User user = users.findByEmail(email)
                .orElseThrow(() -> ApiException.unauthorized("CREDENCIAIS_INVALIDAS", "E-mail ou senha incorretos."));
        if (!authProvider.verify(user, password)) {
            throw ApiException.unauthorized("CREDENCIAIS_INVALIDAS", "E-mail ou senha incorretos.");
        }
        return tokensFor(user);
    }

    @Transactional(readOnly = true)
    public TokenResponse refresh(String refreshToken) {
        AuthPrincipal principal = jwt.parseRefreshToken(refreshToken);
        if (principal == null) {
            throw ApiException.unauthorized("TOKEN_INVALIDO", "Refresh token inválido ou expirado.");
        }
        User user = users.findById(principal.userId())
                .orElseThrow(() -> ApiException.unauthorized("TOKEN_INVALIDO", "Usuário não encontrado."));
        return tokensFor(user);
    }

    @Transactional(readOnly = true)
    public MeResponse me(String userId) {
        User user = users.findById(userId)
                .orElseThrow(() -> ApiException.unauthorized("NAO_AUTENTICADO", "Usuário não encontrado."));
        return new MeResponse(UserDto.from(user), user.getRole(), unitsFor(user));
    }

    private List<UnitDto> unitsFor(User user) {
        List<Unit> resolved;
        if ("OWNER".equals(user.getRole()) || "MANAGER".equals(user.getRole()) || "CLIENT".equals(user.getRole())) {
            resolved = units.findByTenantId(user.getTenantId());
        } else {
            List<String> unitIds = memberships.findByUserId(user.getId()).stream()
                    .map(m -> m.getUnitId()).toList();
            resolved = unitIds.isEmpty()
                    ? units.findByTenantId(user.getTenantId())
                    : units.findAllById(unitIds);
        }
        return resolved.stream().map(UnitDto::from).toList();
    }

    private TokenResponse tokensFor(User user) {
        AuthPrincipal principal = new AuthPrincipal(user.getId(), user.getTenantId(), user.getRole());
        return new TokenResponse(jwt.issueAccessToken(principal), jwt.issueRefreshToken(principal));
    }

    private String uniqueSlug(String name) {
        String base = name.toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
        if (base.isBlank()) {
            base = "barbearia";
        }
        String slug = base;
        int i = 1;
        while (units.findBySlug(slug).isPresent()) {
            slug = base + "-" + (++i);
        }
        return slug;
    }
}
