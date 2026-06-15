-- Navalha — schema Fase 1 (MVP)
-- Convenções: PK text (aceita IDs do seed e UUIDs gerados pela app),
-- valores monetários em centavos (int), timestamps timestamptz, enums via varchar + CHECK.

CREATE TABLE tenants (
    id          text PRIMARY KEY,
    name        text NOT NULL,
    theme       text NOT NULL DEFAULT 'CLASSICO' CHECK (theme IN ('CLASSICO','MODERNO','TERRA')),
    plan        text NOT NULL DEFAULT 'TRIAL',
    status      text NOT NULL DEFAULT 'TRIALING' CHECK (status IN ('TRIALING','ACTIVE','PAST_DUE','CANCELED')),
    trial_ends_at timestamptz,
    created_at  timestamptz NOT NULL DEFAULT now(),
    updated_at  timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE units (
    id          text PRIMARY KEY,
    tenant_id   text NOT NULL REFERENCES tenants(id),
    name        text NOT NULL,
    slug        text NOT NULL UNIQUE,
    address     text,
    city        text,
    state       text,
    timezone    text NOT NULL DEFAULT 'America/Sao_Paulo',
    public_booking_enabled boolean NOT NULL DEFAULT true,
    opening_hours jsonb,
    created_at  timestamptz NOT NULL DEFAULT now(),
    updated_at  timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX idx_units_tenant ON units(tenant_id);

CREATE TABLE users (
    id          text PRIMARY KEY,
    tenant_id   text NOT NULL REFERENCES tenants(id),
    name        text NOT NULL,
    email       text NOT NULL UNIQUE,
    phone       text,
    role        text NOT NULL CHECK (role IN ('OWNER','MANAGER','RECEPTION','BARBER','CLIENT')),
    avatar_url  text,
    password_hash text,
    supabase_auth_id uuid,
    created_at  timestamptz NOT NULL DEFAULT now(),
    updated_at  timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX idx_users_tenant ON users(tenant_id);

CREATE TABLE unit_memberships (
    id          text PRIMARY KEY,
    tenant_id   text NOT NULL REFERENCES tenants(id),
    user_id     text NOT NULL REFERENCES users(id),
    unit_id     text NOT NULL REFERENCES units(id),
    role_in_unit text,
    UNIQUE (user_id, unit_id)
);
CREATE INDEX idx_memberships_unit ON unit_memberships(unit_id);

CREATE TABLE barber_profiles (
    id          text PRIMARY KEY,
    tenant_id   text NOT NULL REFERENCES tenants(id),
    user_id     text NOT NULL REFERENCES users(id),
    unit_id     text NOT NULL REFERENCES units(id),
    display_name text NOT NULL,
    bio         text,
    specialties text[] NOT NULL DEFAULT '{}',
    public_slug text NOT NULL UNIQUE,
    rating_avg  numeric(3,2) NOT NULL DEFAULT 0,
    avatar_url  text,
    created_at  timestamptz NOT NULL DEFAULT now(),
    updated_at  timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX idx_barbers_unit ON barber_profiles(unit_id);

CREATE TABLE services (
    id          text PRIMARY KEY,
    tenant_id   text NOT NULL REFERENCES tenants(id),
    unit_id     text NOT NULL REFERENCES units(id),
    name        text NOT NULL,
    category    text,
    price_cents integer NOT NULL,
    duration_min integer NOT NULL,
    active      boolean NOT NULL DEFAULT true,
    created_at  timestamptz NOT NULL DEFAULT now(),
    updated_at  timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX idx_services_unit ON services(unit_id);

CREATE TABLE clients (
    id          text PRIMARY KEY,
    tenant_id   text NOT NULL REFERENCES tenants(id),
    name        text NOT NULL,
    phone       text NOT NULL,
    email       text,
    since       date,
    segment     text NOT NULL DEFAULT 'NORMAL' CHECK (segment IN ('NORMAL','REGULAR','PLATINUM')),
    no_show_count integer NOT NULL DEFAULT 0,
    total_visits  integer NOT NULL DEFAULT 0,
    blocked     boolean NOT NULL DEFAULT false,
    preferred_barber_id text,
    notes       text,
    created_at  timestamptz NOT NULL DEFAULT now(),
    updated_at  timestamptz NOT NULL DEFAULT now(),
    UNIQUE (tenant_id, phone)
);
CREATE INDEX idx_clients_tenant ON clients(tenant_id);

CREATE TABLE appointments (
    id          text PRIMARY KEY,
    tenant_id   text NOT NULL REFERENCES tenants(id),
    unit_id     text NOT NULL REFERENCES units(id),
    code        text NOT NULL,
    client_id   text NOT NULL REFERENCES clients(id),
    barber_id   text NOT NULL REFERENCES barber_profiles(id),
    starts_at   timestamptz NOT NULL,
    duration_min integer NOT NULL,
    status      text NOT NULL DEFAULT 'PENDING'
                CHECK (status IN ('PENDING','CONFIRMED','IN_SERVICE','DONE','PAID','NO_SHOW','CANCELED','WAITLIST','OVERBOOK')),
    total_cents integer NOT NULL DEFAULT 0,
    source      text NOT NULL DEFAULT 'RECEPTION'
                CHECK (source IN ('PUBLIC_LINK','MARKETPLACE','WHATSAPP','RECEPTION','CLIENT_APP')),
    no_show_risk numeric(4,3),
    created_at  timestamptz NOT NULL DEFAULT now(),
    updated_at  timestamptz NOT NULL DEFAULT now(),
    UNIQUE (unit_id, code)
);
CREATE INDEX idx_appointments_unit_start ON appointments(unit_id, starts_at);
CREATE INDEX idx_appointments_barber_start ON appointments(barber_id, starts_at);

CREATE TABLE appointment_items (
    id          text PRIMARY KEY,
    appointment_id text NOT NULL REFERENCES appointments(id) ON DELETE CASCADE,
    service_id  text NOT NULL REFERENCES services(id),
    price_cents integer NOT NULL,
    duration_min integer NOT NULL
);
CREATE INDEX idx_items_appointment ON appointment_items(appointment_id);

CREATE TABLE work_shifts (
    id          text PRIMARY KEY,
    tenant_id   text NOT NULL REFERENCES tenants(id),
    barber_id   text NOT NULL REFERENCES barber_profiles(id),
    unit_id     text NOT NULL REFERENCES units(id),
    weekday     integer NOT NULL CHECK (weekday BETWEEN 0 AND 6),
    start_time  time NOT NULL,
    end_time    time NOT NULL
);
CREATE INDEX idx_shifts_barber ON work_shifts(barber_id);

CREATE TABLE time_blocks (
    id          text PRIMARY KEY,
    tenant_id   text NOT NULL REFERENCES tenants(id),
    barber_id   text NOT NULL REFERENCES barber_profiles(id),
    starts_at   timestamptz NOT NULL,
    ends_at     timestamptz NOT NULL,
    reason      text NOT NULL DEFAULT 'OUTRO' CHECK (reason IN ('FERIAS','ALMOCO','REUNIAO','OUTRO'))
);
CREATE INDEX idx_blocks_barber ON time_blocks(barber_id);

CREATE TABLE cash_sessions (
    id          text PRIMARY KEY,
    tenant_id   text NOT NULL REFERENCES tenants(id),
    unit_id     text NOT NULL REFERENCES units(id),
    opened_by   text NOT NULL REFERENCES users(id),
    opened_at   timestamptz NOT NULL DEFAULT now(),
    closed_at   timestamptz,
    opening_float_cents integer NOT NULL DEFAULT 0,
    expected_cents integer,
    counted_cents  integer,
    status      text NOT NULL DEFAULT 'OPEN' CHECK (status IN ('OPEN','CLOSED'))
);
CREATE INDEX idx_cash_unit ON cash_sessions(unit_id);

CREATE TABLE payments (
    id          text PRIMARY KEY,
    tenant_id   text NOT NULL REFERENCES tenants(id),
    unit_id     text NOT NULL REFERENCES units(id),
    appointment_id text REFERENCES appointments(id),
    cash_session_id text REFERENCES cash_sessions(id),
    method      text NOT NULL CHECK (method IN ('PIX','CARD','CASH')),
    amount_cents integer NOT NULL,
    change_cents integer,
    status      text NOT NULL DEFAULT 'PAID' CHECK (status IN ('PENDING','PAID','REFUNDED')),
    created_at  timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX idx_payments_session ON payments(cash_session_id);

CREATE TABLE loyalty_cards (
    id          text PRIMARY KEY,
    tenant_id   text NOT NULL REFERENCES tenants(id),
    client_id   text NOT NULL UNIQUE REFERENCES clients(id),
    stamps      integer NOT NULL DEFAULT 0,
    target      integer NOT NULL DEFAULT 10,
    rewards_available integer NOT NULL DEFAULT 0
);

CREATE TABLE waitlist_entries (
    id          text PRIMARY KEY,
    tenant_id   text NOT NULL REFERENCES tenants(id),
    unit_id     text NOT NULL REFERENCES units(id),
    client_id   text NOT NULL REFERENCES clients(id),
    service_id  text REFERENCES services(id),
    preferred_barber_id text REFERENCES barber_profiles(id),
    status      text NOT NULL DEFAULT 'WAITING',
    created_at  timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX idx_waitlist_unit ON waitlist_entries(unit_id);

CREATE TABLE onboarding_state (
    id          text PRIMARY KEY,
    tenant_id   text NOT NULL UNIQUE REFERENCES tenants(id),
    current_step integer NOT NULL DEFAULT 1,
    steps       jsonb NOT NULL DEFAULT '[]',
    published   boolean NOT NULL DEFAULT false,
    created_at  timestamptz NOT NULL DEFAULT now(),
    updated_at  timestamptz NOT NULL DEFAULT now()
);
