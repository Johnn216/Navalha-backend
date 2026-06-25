# Navalha Backend

REST API multi-tenant (SaaS B2B + rotas públicas B2C) para o projeto Navalha. Substitui os mocks MSW do frontend `Navalha-frontend` quando `NEXT_PUBLIC_USAR_MOCKS=false`.

- **Stack:** Java 17 + Spring Boot 3.3 + Maven
- **Banco:** PostgreSQL (Supabase) com `tenant_id` em todas as tabelas de negócio + migrations Flyway
- **Auth:** JWT (access + refresh) emitido pelo backend; provider de credenciais plugável (`local` BCrypt ou `supabase` GoTrue)
- **Prefixo da API:** `/api/v1`
- **Porta dev:** `3001` (o frontend roda na `3000`)

## Contrato

O contrato vivo está no repositório do frontend:

- `src/compartilhado/mocks/handlers/index.ts` — endpoints e respostas
- `src/compartilhado/mocks/dados-sementes.ts` — seed de demonstração (espelhado aqui)
- `design_handoff_navalha/API.md`, `DATA_MODEL.md`, `ARCHITECTURE.md`
- `docs/INTEGRACAO_BACKEND.md`

Convenções:

- Moeda em **centavos** (integer)
- Datas ISO-8601 com timezone (`America/Sao_Paulo`)
- Erros: `{ "error": { "code", "message", "details?" } }`
- Paginação: `{ "data": [], "meta": { "page", "limit", "total", "total_pages" } }`

## Como rodar

### 1. Banco de dados

Opção A — Postgres local via Docker:

```bash
docker compose up -d
```

Opção B — Supabase: crie um projeto e use a connection string (forma JDBC) em `DATABASE_URL`.

### 2. Variáveis de ambiente

```bash
cp .env.example .env
```

Ajuste `DATABASE_URL`, `DATABASE_USER`, `DATABASE_PASSWORD`, `JWT_SECRET`, `JWT_REFRESH_SECRET` e `CORS_ORIGIN`.

As variáveis do `.env` precisam estar exportadas no ambiente (o Spring lê do environment). No PowerShell:

```powershell
Get-Content .env | Where-Object { $_ -and -not $_.StartsWith('#') } | ForEach-Object {
  $k,$v = $_ -split '=',2; [Environment]::SetEnvironmentVariable($k,$v)
}
```

### 3. Subir a API

```bash
mvn spring-boot:run
```

A API sobe em `http://localhost:3001/api/v1`. Health check: `GET http://localhost:3001/health`.

Na primeira execução o Flyway cria o schema e o seed popula os dados demo (igual aos mocks do frontend).

## Usuários demo (seed)

Todos com senha `demo123`:

| Papel | E-mail |
|---|---|
| OWNER | dono@navalha.com |
| RECEPTION | recepcao@navalha.com |
| BARBER | rafael@navalha.com |
| CLIENT | ricardo@email.com |

Tenant `tenant-navalha-001`, unidade `unit-centro-001` (slug `navalha-centro`).

## Autenticação

`AUTH_PROVIDER` controla a verificação de credenciais:

- `local` (padrão): valida `password_hash` BCrypt na tabela `users`. Funciona offline e é usado nos testes/seed.
- `supabase`: valida via GoTrue (`/auth/v1/token`) do Supabase Auth. Requer `SUPABASE_URL` e chaves.

Em ambos os casos o backend emite o **JWT Navalha** com claims `user_id`, `tenant_id`, `role`, conforme o contrato esperado pelo frontend. O frontend guarda os tokens em `localStorage` (`navalha-token`, `navalha-refresh`) e renova em 401 via `POST /auth/refresh`.

## Endpoints (Fase 1 — MVP)

- Auth/Tenancy: `POST /auth/signup`, `POST /auth/login`, `POST /auth/refresh`, `GET /me`, `GET /tenant`, `PATCH /tenant`, `GET /units`, `POST /units`, `PATCH /units/:id`
- Catálogo: `GET/POST /services`, `PATCH/DELETE /services/:id`
- Equipe: `GET /barbers`, `GET /barbers/:id`, `POST /barbers/:id/shifts`, `POST /barbers/:id/blocks`, `DELETE /barbers/:id/blocks/:blockId`
- Agenda: `GET /availability`, `GET/POST /appointments`, `GET /appointments/:id`, `PATCH /appointments/:id/status`, `POST /appointments/:id/confirm`, `POST /appointments/:id/cancel`
- Fila: `GET/POST /waitlist`
- Público: `GET /public/u/:slug`, `GET /public/u/:slug/availability`, `POST /public/u/:slug/book`, `GET /public/marketplace`
- Onboarding: `GET /onboarding`, `PATCH /onboarding/steps/:n`, `POST /onboarding/publish`
- CRM: `GET /clients`, `GET/PATCH /clients/:id`, `GET /clients/:id/loyalty`, `POST /clients/:id/loyalty/redeem`
- Caixa: `POST /cash/sessions/open`, `GET /cash/sessions/current`, `POST /cash/sessions/:id/close`, `POST /payments`, `POST /payments/pix/intent`

Fase 2+ (metrics, commission, WhatsApp, products, plans, portfolio, realtime, webhooks) está no roadmap e não bloqueia a integração da Fase 1.

## Testes

```bash
mvn test
```

## Deploy (Google Cloud Run)

Build e deploy a partir do código-fonte:

```bash
gcloud run deploy navalha-backend \
  --source . \
  --region southamerica-east1 \
  --allow-unauthenticated \
  --port 3001 \
  --set-env-vars CORS_ORIGIN=https://your-app.netlify.app,AUTH_PROVIDER=local \
  --set-secrets DATABASE_URL=navalha-db-url:latest,DATABASE_PASSWORD=navalha-db-pass:latest,JWT_SECRET=navalha-jwt:latest,JWT_REFRESH_SECRET=navalha-jwt-refresh:latest
```

Ou via pipeline `cloudbuild.yaml` (`gcloud builds submit --config cloudbuild.yaml`).

No frontend (Netlify), configure:

```
NEXT_PUBLIC_API_URL=https://<cloud-run-url>/api/v1
NEXT_PUBLIC_USAR_MOCKS=false
```

## Estrutura

```
src/main/java/com/navalha/
├── config/        # Security, CORS, JWT, Supabase, path prefix, seed
├── common/        # api (erros, paginação), security (filtro JWT, tenant context)
└── modules/       # auth, tenants, onboarding, catalog, team,
                   # appointments, waitlist, publicapi, clients, cash
src/main/resources/db/migration/   # Flyway V1 schema, V2 seed
```
## Desenvolvimento e Inteligência Artificial

Este projeto foi planejado e construído com o auxílio de modelos de Inteligência Artificial, divididos estrategicamente em duas frentes de trabalho:

### Planejamento e Engenharia de Código
A arquitetura, a lógica do sistema e o planejamento das funcionalidades foram desenvolvidos em colaboração com o Claude 3.5 Sonnet.
* **Escopo de atuação:** Estruturação de pastas, escrita de código, refatoração e resolução de problemas de lógica de programação.

### Geração de Imagens e Ativos Visuais
A identidade visual e as ilustrações do projeto foram geradas utilizando o Google Gemini.
* **Escopo de atuação:** Criação de imagens conceituais, texturas e elementos gráficos que compõem a interface e a ambientação do projeto.

---

