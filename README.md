# ProcureFlow

Purchase Order and Inventory Management System

ProcureFlow is a portfolio project for managing a business purchasing workflow: request goods, approve demand, create a supplier purchase order, record partial or complete delivery, and update inventory with an auditable stock ledger.

## Project status

Phase 1 is in progress. Product scope, architecture decisions, data model, API outline, repository structure, and project setup are being established before feature implementation.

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

Open `http://localhost:5173`. Node.js 26 LTS is the project target; the current machine has Node 25.8.1, which is outside the supported LTS line.

### Full stack (after prerequisites are installed)

```bash
cp .env.example .env
docker compose up -d postgres
cd backend
mvn spring-boot:run
```

In a second terminal, run the frontend commands above. The Vite dev server proxies `/api` and `/actuator` to `http://localhost:8080`.

The current machine has no Java runtime, Maven, or Docker, and network DNS currently prevents Homebrew from fetching packages. The backend and database checks are therefore still blocked on local prerequisites; do not mark Phase 1 complete until the full stack and CI exit gates pass.

## Documentation

- [Phase 1 product specification](docs/phase-1-product-spec.md)
- [Architecture and decisions](docs/architecture.md)
- [Data model](docs/data-model.md)
- [API outline](docs/api-contract.md)
- [Delivery roadmap](docs/phase-roadmap.md)
- [Phase 1 readiness checklist](docs/phase-1-readiness.md)

## Security basics

Never commit `.env`, production secrets, real supplier data, or database dumps. Demo fixtures will use synthetic data and a local-only profile.
