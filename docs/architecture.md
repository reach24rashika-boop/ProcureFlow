# Architecture and Decisions

## System shape

ProcureFlow is a modular monolith with a separate React browser application. Spring Boot owns business rules, authorization, transactions, persistence, and external side effects. PostgreSQL is the source of truth. The browser never writes directly to the database.

```text
React + TypeScript browser
          |
          | HTTPS, JSON, secure session cookie, CSRF token
          v
Spring Boot REST API
  |-- identity and access
  |-- catalogue and vendors
  |-- purchase requests and approvals
  |-- purchase orders and receiving
  |-- inventory ledger and reports
  |-- notification outbox worker
          |
          v
PostgreSQL + Flyway migrations
```

## Technology choices

- **Java 25 LTS:** current long-term-support Java line; verify local JDK and compatible tooling before implementation.
- **Spring Boot 4.2:** current stable line checked for Phase 1. Use official starter names and a locked Maven dependency tree.
- **React + TypeScript + Vite:** client application with static build artifacts served by the deployment platform or reverse proxy.
- **PostgreSQL:** relational constraints and transactions suit the request/order/receipt relationships.
- **Spring Data JPA:** persistence and transaction boundaries for application services. Use explicit query predicates and avoid exposing JPA entities as API payloads.
- **Flyway:** versioned SQL migrations; schema changes are reviewed and deployed from source control.
- **Cookie session security:** secure, HttpOnly, SameSite cookies with CSRF protection for state-changing requests. Keep UI and API behind one trusted origin in production when practical.
- **Maven:** single dependency management/build workflow for backend. Frontend uses npm lockfile.

## Backend module boundaries

```text
com.procureflow
  identity/       users, login, roles, current actor
  catalogue/      products, units, SKU rules
  vendors/        supplier data
  requests/       request header, lines, submission and state rules
  approvals/      assignment, decision, approval history
  purchasing/     purchase orders, line snapshots, send state
  receiving/      receipts, idempotency, accepted/rejected quantities
  inventory/      stock balance, movement ledger, reconciliation
  notifications/  outbox, email adapter, retry worker
  audit/          structured business events
  common/         error model, request context, shared primitives
```

Each module owns its application service and repository. Controllers translate HTTP to commands and responses. Services enforce state and permission rules. Database transactions stay inside application service operations that need atomicity.

## Request lifecycle

1. Browser submits a typed JSON command and CSRF token.
2. Security filters authenticate the session and validate CSRF.
3. Controller validates DTO shape and calls an application service.
4. Service checks actor role, resource scope, current state, and optimistic version.
5. Repository query includes resource identifiers and permitted scope.
6. Database constraints and one transaction protect write invariants.
7. Response returns a safe DTO and stable error code where relevant.
8. Notification intent is written to an outbox and handled asynchronously.

## Decisions

### ADR-001: Modular monolith

**Decision:** One backend deployment with distinct business modules.

**Reason:** Receiving and inventory updates must commit together. One database transaction is simpler and more reliable than distributed messaging for the MVP.

**Trade-off:** Modules are not independently deployed. Keep module APIs clear so future extraction remains possible if operational evidence supports it.

### ADR-002: Browser session and CSRF

**Decision:** Use Spring Security session authentication with Secure, HttpOnly, SameSite cookies and CSRF protection.

**Reason:** The application is a first-party browser tool. Avoid storing bearer tokens in browser local storage. Production should use HTTPS and a single trusted public origin.

### ADR-003: Ledger plus balance projection

**Decision:** Keep append-only stock movements and a current product balance updated atomically.

**Reason:** The balance supports fast display; the ledger explains and reconciles every change.

### ADR-004: Transactional notification outbox

**Decision:** Persist notification intent in the same transaction as a business state change; a worker delivers it later.

**Reason:** Email provider downtime must not make order/receipt state ambiguous. Worker processing uses bounded retries and idempotency.

## Deployment assumptions

Use a managed or self-hosted PostgreSQL database, a Java-compatible application runtime, HTTPS reverse proxy or platform, secret manager, backup policy, and one controlled migration step before application rollout. Do not claim production deployment until a real environment is configured and verified.
