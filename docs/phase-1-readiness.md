# Phase 1 Readiness Checklist

Phase 1 is the project foundation. It is complete only when every exit check below has evidence.

## Completed in this workspace

- [x] MVP scope, non-goals, actors, workflows, and business invariants documented.
- [x] Architecture, data model, and API outline documented.
- [x] React and Spring Boot project skeletons created.
- [x] PostgreSQL 17 Compose service and local-only environment template created.
- [x] GitHub Actions workflow defined for PostgreSQL-backed backend checks and frontend checks.
- [x] Local Git repository initialized on `main`.
- [x] Java 25, Maven 3.10.3, Node 26.15.1, Docker Desktop, and Docker Compose are installed and available in new zsh terminals.
- [x] PostgreSQL 17 starts healthy on host port `5433` (kept separate from the existing local PostgreSQL on `5432`).
- [x] Backend `mvn --batch-mode verify` passed against PostgreSQL 17.
- [x] Live `/actuator/health` returned HTTP 200 and `status: UP` without database details.
- [x] Clean frontend dependency install passed on Node 26.15.1.
- [x] Frontend TypeScript check passed.
- [x] Frontend unit suite passed (1 test).
- [x] Frontend production build passed.
- [x] Production dependency audit reported 0 vulnerabilities.
- [x] A clean temporary clone passed the same frontend and backend checks.

## Local Phase 1 exit gates

- [x] Product scope, architecture, schema/API plan, starter projects, local database, health check, and CI workflow are in place.
- [x] Backend and frontend checks pass locally on the documented toolchain.
- [x] A clean local clone builds and passes both test suites against PostgreSQL.
- [x] Local PostgreSQL does not collide with the existing PostgreSQL service on port `5432`.

The GitHub Actions workflow is ready. It has not run on GitHub because this repository does not have a GitHub remote yet; connecting or publishing a repository can be done separately.

## Setup notes

Java 25 and Docker Desktop were installed from their official Homebrew casks. Maven 3.10.3 was installed from Homebrew. Node 26.15.1 was downloaded from the official Node.js distribution, SHA-256 verified, and installed in `~/.local/opt/node-v26.15.1`; `.zprofile` sets Java 25 and Node 26 for new zsh terminals.

Hosted CI remains unverified until a GitHub remote is configured and the workflow runs there.
