# ProcureFlow

Purchase Order and Inventory Management System

ProcureFlow is a portfolio project for managing a business purchasing workflow: request goods, approve demand, create a supplier purchase order, record partial or complete delivery, and update inventory with an auditable stock ledger.

## Project status

Phases 1–6 are implemented locally. Phase 4 adds approved-request purchase orders, partial receipts, idempotent inventory posting, and a stock ledger. Phase 5 adds dashboard, stock PDF, activity reporting, and an optional retrying email outbox. Phase 6 adds synthetic demo data, container deployment files, hardening checks, and portfolio documentation. Backend and frontend checks pass locally. GitHub Actions runs on pushes to `main`. External SMTP delivery is optional and disabled by default. A public hosted demo uses synthetic records and a separate database schema.

## Planned stack

- Java 25 LTS and Spring Boot 4.2
- React 19 with TypeScript and Vite 8
- PostgreSQL 17, Spring Data JPA, and Flyway
- Spring Security, Bean Validation, JUnit, and PostgreSQL integration tests
- Docker Compose for local PostgreSQL and GitHub Actions for CI

Version choices are based on official current release information checked on 22 December 2026. Spring Boot 4.2.0 requires Java 17+ and supports through Java 27. Vite 8 requires Node 20.19+ or 22.12+. Use a supported Node LTS release for day-to-day development.

## Repository layout

```text
backend/             Spring Boot REST API
frontend/            React + TypeScript user interface
docs/                Product and architecture decisions
compose.yaml         Local PostgreSQL service
```

## Prerequisites

- Java 25 JDK
- Maven 3.6.3+
- Node.js 26 LTS and npm
- Docker Desktop with Docker Compose

## Local setup

### Frontend (available now)

```bash
cd frontend
npm ci
npm run dev
```

Open `http://localhost:5173`. Node.js 26 is the project target.

### Full stack (after prerequisites are installed)

```bash
cp .env.example .env
docker compose up -d postgres
set -a
source .env
set +a
export SPRING_PROFILES_ACTIVE=local
cd backend && mvn spring-boot:run
```

In a second terminal, run the frontend commands above. The Vite dev server proxies `/api` and `/actuator` to `http://localhost:8080`.

For the local browser session cookie, use the local profile. To create the first administrator, set `APP_BOOTSTRAP_ADMIN_EMAIL` and a unique password of 12 to 72 UTF-8 bytes in `.env` before starting Spring. The bootstrap path never uses a built-in password and will not replace existing credentials. If that email already belongs to an inactive or non-admin account, startup fails and requires explicit resolution.

## Phase 2 APIs

- `GET /api/v1/auth/csrf`, `POST /api/v1/auth/login`, `GET /api/v1/auth/me`, and CSRF-protected `POST /api/v1/auth/logout`.
- Admin-only user management under `/api/v1/users`.
- Authenticated product search/read and admin-only writes under `/api/v1/products`.
- Buyer/admin vendor operations under `/api/v1/vendors`.
- Requester-owned drafts and request history under `/api/v1/purchase-requests`; only approvers/admins can decide submitted requests, and self-approval is blocked.

Browser authentication uses a server session cookie, not local storage. State-changing requests require a CSRF token. Login attempts are limited per client IP in the running application process. This in-memory limiter suits this single-instance portfolio setup; a multi-instance deployment needs a shared limiter or trusted gateway policy. Product/vendor search is paginated and sort fields are allowlisted. Deactivate referenced catalogue records instead of deleting them.

Request drafts carry an optimistic version. Submissions and approval decisions are transactional, state-checked, and recorded in an audit table. Approval decisions are unique per request. Request lines store product name/SKU snapshots, positive quantity, and estimated price in integer minor units.

The Docker database publishes on host port `5433` so it does not collide with an existing local PostgreSQL service on `5432`. The complete local phase gates passed; hosted CI still needs to run after the repository is connected to GitHub.

## Public demo deployment

The Railway deployment builds the React frontend into the Spring Boot application and serves both from one HTTPS origin. Configure `DATABASE_URL` with a dedicated PostgreSQL schema, set unique `APP_BOOTSTRAP_ADMIN_EMAIL` and `APP_BOOTSTRAP_ADMIN_PASSWORD` Railway secrets, and set `APP_DEMO_SEED=true` only for a disposable demo environment. Do not commit or reuse deployment credentials.

## Documentation

- [Phase 1 product specification](docs/phase-1-product-spec.md)
- [Architecture and decisions](docs/architecture.md)
- [Data model](docs/data-model.md)
- [API outline](docs/api-contract.md)
- [Delivery roadmap](docs/phase-roadmap.md)
- [Phase 1 readiness checklist](docs/phase-1-readiness.md)
- [Deployment guide](docs/deployment.md)
- [Interview preparation](docs/interview-prep.md)

## Security basics

Never commit `.env`, production secrets, real supplier data, or database dumps. Demo fixtures will use synthetic data and a local-only profile.
