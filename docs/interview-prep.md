# ProcureFlow interview notes

## One minute overview

ProcureFlow is a role-based purchasing and inventory workflow. A requester creates a versioned draft with product lines and submits it. A different approver records a final decision. A buyer can turn an approved request into a purchase order for an active vendor. A receiver records partial deliveries with an idempotency key. The accepted quantity updates product stock and appends a stock movement in the same database transaction.

## Architecture choices

- React and TypeScript use a same-origin API proxy and an HttpOnly server session; credentials and session identifiers are not stored in local storage.
- Spring Boot services own workflow transitions and authorization. DTO validation and database constraints provide separate checks.
- PostgreSQL and Flyway keep schema changes explicit. JPA version columns protect editable drafts; a database row lock serializes receipt writes for each order.
- Receipt retries compare a canonical payload hash. Repeating the same key and payload returns the original receipt, while a changed payload conflicts.
- Integer minor units avoid floating-point prices. Product name/SKU snapshots preserve what a requester ordered if the catalogue changes later.
- Purchase orders, receipts, inventory updates, stock movements, and notification intent are persisted in one transaction. SMTP delivery happens later from the outbox, so mail downtime does not roll back the order.

## Security boundaries

Anonymous API calls return 401; role violations return 403. A requester cannot read another request or approve their own. Mutations require session-bound CSRF tokens. Passwords use BCrypt. Request state and version are checked on every write. Sort keys and page sizes are allowlisted/bounded. Errors hide SQL and stack traces. The in-memory login limiter is for one application instance; multi-instance deployment needs a shared limiter or gateway policy.

## Discuss trade-offs honestly

- The first version allows any active APPROVER or ADMIN to decide a submitted request; it does not implement approval routing/thresholds.
- A rejected request is final in this workflow. Revisions and resubmission need a new request.
- The SMTP worker is opt-in and needs configured SMTP credentials. Without configuration, send intent remains visible in the outbox summary.
- Receipt-level pessimistic locking and database uniqueness protect same-order updates; test coverage proves retry and over-receipt behavior. A production deployment should add a load/concurrency test against the chosen database sizing and monitor lock time.
- The local compose file is for development. The production example still needs TLS termination, secrets management, backups, alerting, and restore tests.

## Useful commands

```bash
cd backend && mvn --batch-mode verify
cd ../frontend && npm ci && npm run check && npm audit --audit-level=high
```

Integration tests use the configured database. For a local safe run, set `DATABASE_URL` to a dedicated empty test database; never point the test suite at a database containing data you need.
