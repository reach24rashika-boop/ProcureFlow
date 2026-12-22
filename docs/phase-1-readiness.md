# Phase 1 Readiness Checklist

Phase 1 is the project foundation. It is complete only when every exit check below has evidence.

## Completed in this workspace

- [x] MVP scope, non-goals, actors, workflows, and business invariants documented.
- [x] Architecture, data model, and API outline documented.
- [x] React and Spring Boot project skeletons created.
- [x] PostgreSQL 17 Compose service and local-only environment template created.
- [x] GitHub Actions workflow defined for PostgreSQL-backed backend checks and frontend checks.
- [x] Local Git repository initialized on `main`.
- [x] Frontend TypeScript check passed.
- [x] Frontend unit suite passed (1 test).
- [x] Frontend production build passed.

## Still required before Phase 1 is complete

- [ ] Install Java 25 JDK, Maven, Node.js 26 LTS, and Docker-compatible runtime.
- [ ] Start PostgreSQL from `compose.yaml` and verify its health check.
- [ ] Run `mvn --batch-mode verify` in `backend` against PostgreSQL.
- [ ] Confirm Spring Boot `/actuator/health` returns healthy without exposing details.
- [ ] Run `npm ci && npm run check` on Node.js 26.
- [ ] Push the project to its GitHub repository and confirm the CI workflow succeeds on a clean checkout.

## Current blocker

This Mac currently has Node.js 25.8.1 but no Java runtime, Maven, or Docker. Installing the required tools with Homebrew was attempted, but Homebrew could not resolve `ghcr.io` or `formulae.brew.sh`; no packages were installed. Backend, database, and hosted CI results remain unverified. The phase must stay marked in progress until those checks pass.
