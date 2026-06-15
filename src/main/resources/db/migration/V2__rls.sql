-- Row-Level Security (recomendado no Supabase).
-- O backend Spring conecta como dono das tabelas (role `postgres`) e portanto
-- ignora RLS (owner bypass, sem FORCE). Habilitar RLS sem policies permissivas
-- nega por padrão o acesso direto via PostgREST aos roles `anon`/`authenticated`,
-- que é o comportamento desejado: o frontend só acessa dados através desta API.
-- Em Postgres local (superuser) o efeito é o mesmo: o backend continua funcionando.

ALTER TABLE tenants            ENABLE ROW LEVEL SECURITY;
ALTER TABLE units              ENABLE ROW LEVEL SECURITY;
ALTER TABLE users              ENABLE ROW LEVEL SECURITY;
ALTER TABLE unit_memberships   ENABLE ROW LEVEL SECURITY;
ALTER TABLE barber_profiles    ENABLE ROW LEVEL SECURITY;
ALTER TABLE services           ENABLE ROW LEVEL SECURITY;
ALTER TABLE clients            ENABLE ROW LEVEL SECURITY;
ALTER TABLE appointments       ENABLE ROW LEVEL SECURITY;
ALTER TABLE appointment_items  ENABLE ROW LEVEL SECURITY;
ALTER TABLE work_shifts        ENABLE ROW LEVEL SECURITY;
ALTER TABLE time_blocks        ENABLE ROW LEVEL SECURITY;
ALTER TABLE cash_sessions      ENABLE ROW LEVEL SECURITY;
ALTER TABLE payments           ENABLE ROW LEVEL SECURITY;
ALTER TABLE loyalty_cards      ENABLE ROW LEVEL SECURITY;
ALTER TABLE waitlist_entries   ENABLE ROW LEVEL SECURITY;
ALTER TABLE onboarding_state   ENABLE ROW LEVEL SECURITY;
