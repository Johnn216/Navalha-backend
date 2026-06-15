package com.navalha.config;

import com.navalha.modules.appointments.AppointmentItemRepository;
import com.navalha.modules.appointments.AppointmentRepository;
import com.navalha.modules.appointments.domain.Appointment;
import com.navalha.modules.appointments.domain.AppointmentItem;
import com.navalha.modules.auth.UserRepository;
import com.navalha.modules.auth.domain.User;
import com.navalha.modules.auth.provider.AuthProvider;
import com.navalha.modules.cash.CashSessionRepository;
import com.navalha.modules.cash.domain.CashSession;
import com.navalha.modules.catalog.ServiceRepository;
import com.navalha.modules.catalog.domain.ServiceEntity;
import com.navalha.modules.clients.ClientRepository;
import com.navalha.modules.clients.LoyaltyCardRepository;
import com.navalha.modules.clients.domain.Client;
import com.navalha.modules.clients.domain.LoyaltyCard;
import com.navalha.modules.onboarding.OnboardingRepository;
import com.navalha.modules.onboarding.OnboardingService;
import com.navalha.modules.onboarding.domain.OnboardingState;
import com.navalha.modules.team.BarberProfileRepository;
import com.navalha.modules.team.WorkShiftRepository;
import com.navalha.modules.team.domain.BarberProfile;
import com.navalha.modules.team.domain.WorkShift;
import com.navalha.modules.tenants.TenantRepository;
import com.navalha.modules.tenants.UnitMembershipRepository;
import com.navalha.modules.tenants.UnitRepository;
import com.navalha.modules.tenants.domain.Tenant;
import com.navalha.modules.tenants.domain.Unit;
import com.navalha.modules.tenants.domain.UnitMembership;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;

/**
 * Seeds the demo dataset mirroring the frontend mocks (dados-sementes.ts).
 * Idempotent: runs only when the tenant is absent. Disabled with SEED_ENABLED=false.
 */
@Configuration
@ConditionalOnProperty(name = "navalha.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataSeeder {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
    private static final ZoneId SP = ZoneId.of("America/Sao_Paulo");

    private static final String TENANT_ID = "tenant-navalha-001";
    private static final String UNIT_CENTRO_ID = "unit-centro-001";

    @Bean
    ApplicationRunner seedRunner(SeedService seedService) {
        return args -> seedService.seed();
    }

    @Configuration
    static class SeedService {

        private final TenantRepository tenants;
        private final UnitRepository units;
        private final UnitMembershipRepository memberships;
        private final UserRepository users;
        private final BarberProfileRepository barbers;
        private final WorkShiftRepository shifts;
        private final ServiceRepository services;
        private final ClientRepository clients;
        private final LoyaltyCardRepository loyalty;
        private final AppointmentRepository appointments;
        private final AppointmentItemRepository items;
        private final CashSessionRepository cash;
        private final OnboardingRepository onboardingRepo;
        private final OnboardingService onboardingService;
        private final AuthProvider authProvider;

        SeedService(TenantRepository tenants, UnitRepository units, UnitMembershipRepository memberships,
                    UserRepository users, BarberProfileRepository barbers, WorkShiftRepository shifts,
                    ServiceRepository services, ClientRepository clients, LoyaltyCardRepository loyalty,
                    AppointmentRepository appointments, AppointmentItemRepository items,
                    CashSessionRepository cash, OnboardingRepository onboardingRepo,
                    OnboardingService onboardingService, AuthProvider authProvider) {
            this.tenants = tenants;
            this.units = units;
            this.memberships = memberships;
            this.users = users;
            this.barbers = barbers;
            this.shifts = shifts;
            this.services = services;
            this.clients = clients;
            this.loyalty = loyalty;
            this.appointments = appointments;
            this.items = items;
            this.cash = cash;
            this.onboardingRepo = onboardingRepo;
            this.onboardingService = onboardingService;
            this.authProvider = authProvider;
        }

        @Transactional
        public void seed() {
            if (tenants.existsById(TENANT_ID)) {
                return;
            }
            log.info("Seeding Navalha demo data (tenant {})", TENANT_ID);
            OffsetDateTime now = OffsetDateTime.now();

            Tenant tenant = new Tenant();
            tenant.setId(TENANT_ID);
            tenant.setName("Navalha");
            tenant.setTheme("CLASSICO");
            tenant.setPlan("PRO");
            tenant.setStatus("ACTIVE");
            tenant.setUpdatedAt(now);
            tenants.save(tenant);

            Unit centro = new Unit();
            centro.setId(UNIT_CENTRO_ID);
            centro.setTenantId(TENANT_ID);
            centro.setName("Navalha · Centro");
            centro.setSlug("navalha-centro");
            centro.setAddress("Rua das Flores, 142");
            centro.setCity("São Paulo");
            centro.setState("SP");
            centro.setPublicBookingEnabled(true);
            centro.setUpdatedAt(now);
            units.save(centro);

            Unit jardins = new Unit();
            jardins.setId("unit-jardins-001");
            jardins.setTenantId(TENANT_ID);
            jardins.setName("Navalha · Jardins");
            jardins.setSlug("navalha-jardins");
            jardins.setCity("São Paulo");
            jardins.setPublicBookingEnabled(true);
            jardins.setUpdatedAt(now);
            units.save(jardins);

            saveUser("user-owner-001", "Carlos Mendes", "dono@navalha.com", "11999990001", "OWNER", now);
            saveUser("user-reception-001", "Ana Silva", "recepcao@navalha.com", "11999990002", "RECEPTION", now);
            User rafaelUser = saveUser("user-barber-001", "Rafael Santos", "rafael@navalha.com", "11999990003", "BARBER", now);
            saveUser("user-barber-002", "Bruno Mello", "bruno@navalha.com", "11999990004", "BARBER", now);
            saveUser("user-client-001", "Ricardo Albuquerque", "ricardo@email.com", "11988880001", "CLIENT", now);

            membership("user-reception-001", UNIT_CENTRO_ID, "RECEPTION");
            membership("user-barber-001", UNIT_CENTRO_ID, "BARBER");
            membership("user-barber-002", UNIT_CENTRO_ID, "BARBER");

            barber("barber-rafael", "user-barber-001", "Rafael Santos", "Especialista em degradê e visagismo",
                    List.of("degradê", "visagismo", "barba"), "rafael-santos", "4.9", "/avatars/rafael.jpg", now);
            barber("barber-bruno", "user-barber-002", "Bruno Mello", "Barba clássica e navalha",
                    List.of("barba", "navalha"), "bruno-mello", "4.7", "/avatars/bruno.jpg", now);

            service("svc-corte-simples", "Corte simples", "corte", 5000, 30, now);
            service("svc-corte-barba", "Corte degradê + Barba", "combo", 8000, 30, now);
            service("svc-visagismo", "Visagismo + Sobrancelha", "visagismo", 11000, 45, now);

            // Work shifts for both barbers (Mon-Sat 09:00-18:00) so availability resolves.
            for (String barberId : List.of("barber-rafael", "barber-bruno")) {
                for (int weekday = 1; weekday <= 6; weekday++) {
                    workShift(barberId, weekday);
                }
            }

            client("client-ricardo", "Ricardo Albuquerque", "11988880001", "PLATINUM", 0, 14, "barber-rafael",
                    LocalDate.parse("2024-01-15"), now);
            client("client-joao", "João Marcelo", "11988880002", "NORMAL", 0, 1, null, null, now);
            client("client-lucas", "Lucas Andrade", "11988880003", "REGULAR", 1, 6, "barber-rafael", null, now);

            loyaltyCard("client-ricardo", 8, 10, 0);

            LocalDate today = LocalDate.now(SP);
            appointment("apt-0142", "#0142", "client-ricardo", "barber-rafael", today, LocalTime.of(14, 30),
                    30, "IN_SERVICE", 8000, "RECEPTION", "0.05", "svc-corte-barba", 8000);
            appointment("apt-0143", "#0143", "client-joao", "barber-bruno", today, LocalTime.of(15, 0),
                    45, "CONFIRMED", 11000, "PUBLIC_LINK", "0.35", "svc-visagismo", 11000);
            appointment("apt-0144", "#0144", "client-lucas", "barber-rafael", today, LocalTime.of(16, 0),
                    30, "PENDING", 5000, "WHATSAPP", "0.72", "svc-corte-simples", 5000);

            CashSession session = new CashSession();
            session.setId("cash-001");
            session.setTenantId(TENANT_ID);
            session.setUnitId(UNIT_CENTRO_ID);
            session.setOpenedBy("user-reception-001");
            session.setOpeningFloatCents(20000);
            session.setExpectedCents(84000);
            session.setStatus("OPEN");
            cash.save(session);

            OnboardingState onboarding = new OnboardingState();
            onboarding.setId("onb-navalha-001");
            onboarding.setTenantId(TENANT_ID);
            onboarding.setCurrentStep(3);
            onboarding.setSteps(onboardingService.seedSteps(2));
            onboarding.setUpdatedAt(now);
            onboardingRepo.save(onboarding);

            log.info("Seed complete.");
        }

        private User saveUser(String id, String name, String email, String phone, String role, OffsetDateTime now) {
            AuthProvider.CredentialResult cred = authProvider.register(email, "demo123");
            User u = new User();
            u.setId(id);
            u.setTenantId(TENANT_ID);
            u.setName(name);
            u.setEmail(email);
            u.setPhone(phone);
            u.setRole(role);
            u.setPasswordHash(cred.passwordHash());
            u.setSupabaseAuthId(cred.supabaseAuthId());
            u.setUpdatedAt(now);
            return users.save(u);
        }

        private void membership(String userId, String unitId, String roleInUnit) {
            UnitMembership m = new UnitMembership();
            m.setId("mem-" + userId + "-" + unitId);
            m.setTenantId(TENANT_ID);
            m.setUserId(userId);
            m.setUnitId(unitId);
            m.setRoleInUnit(roleInUnit);
            memberships.save(m);
        }

        private void barber(String id, String userId, String displayName, String bio, List<String> specialties,
                            String slug, String rating, String avatar, OffsetDateTime now) {
            BarberProfile b = new BarberProfile();
            b.setId(id);
            b.setTenantId(TENANT_ID);
            b.setUserId(userId);
            b.setUnitId(UNIT_CENTRO_ID);
            b.setDisplayName(displayName);
            b.setBio(bio);
            b.setSpecialties(new java.util.ArrayList<>(specialties));
            b.setPublicSlug(slug);
            b.setRatingAvg(new BigDecimal(rating));
            b.setAvatarUrl(avatar);
            b.setUpdatedAt(now);
            barbers.save(b);
        }

        private void workShift(String barberId, int weekday) {
            WorkShift s = new WorkShift();
            s.setId("shift-" + barberId + "-" + weekday);
            s.setTenantId(TENANT_ID);
            s.setBarberId(barberId);
            s.setUnitId(UNIT_CENTRO_ID);
            s.setWeekday(weekday);
            s.setStartTime(LocalTime.of(9, 0));
            s.setEndTime(LocalTime.of(18, 0));
            shifts.save(s);
        }

        private void service(String id, String name, String category, int priceCents, int durationMin, OffsetDateTime now) {
            ServiceEntity s = new ServiceEntity();
            s.setId(id);
            s.setTenantId(TENANT_ID);
            s.setUnitId(UNIT_CENTRO_ID);
            s.setName(name);
            s.setCategory(category);
            s.setPriceCents(priceCents);
            s.setDurationMin(durationMin);
            s.setActive(true);
            s.setUpdatedAt(now);
            services.save(s);
        }

        private void client(String id, String name, String phone, String segment, int noShow, int visits,
                            String preferredBarber, LocalDate since, OffsetDateTime now) {
            Client c = new Client();
            c.setId(id);
            c.setTenantId(TENANT_ID);
            c.setName(name);
            c.setPhone(phone);
            c.setSegment(segment);
            c.setNoShowCount(noShow);
            c.setTotalVisits(visits);
            c.setPreferredBarberId(preferredBarber);
            c.setSince(since);
            c.setUpdatedAt(now);
            clients.save(c);
        }

        private void loyaltyCard(String clientId, int stamps, int target, int rewards) {
            LoyaltyCard card = new LoyaltyCard();
            card.setId("loyal-" + clientId);
            card.setTenantId(TENANT_ID);
            card.setClientId(clientId);
            card.setStamps(stamps);
            card.setTarget(target);
            card.setRewardsAvailable(rewards);
            loyalty.save(card);
        }

        private void appointment(String id, String code, String clientId, String barberId, LocalDate date,
                                LocalTime time, int durationMin, String status, int totalCents, String source,
                                String risk, String serviceId, int priceCents) {
            OffsetDateTime startsAt = date.atTime(time).atZone(SP).toOffsetDateTime();
            Appointment a = new Appointment();
            a.setId(id);
            a.setTenantId(TENANT_ID);
            a.setUnitId(UNIT_CENTRO_ID);
            a.setCode(code);
            a.setClientId(clientId);
            a.setBarberId(barberId);
            a.setStartsAt(startsAt);
            a.setDurationMin(durationMin);
            a.setStatus(status);
            a.setTotalCents(totalCents);
            a.setSource(source);
            a.setNoShowRisk(new BigDecimal(risk));
            a.setUpdatedAt(OffsetDateTime.now());
            appointments.save(a);

            AppointmentItem item = new AppointmentItem();
            item.setId("item-" + id);
            item.setAppointmentId(id);
            item.setServiceId(serviceId);
            item.setPriceCents(priceCents);
            item.setDurationMin(durationMin);
            items.save(item);
        }
    }
}
