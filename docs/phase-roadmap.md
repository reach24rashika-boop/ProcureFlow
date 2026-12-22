# ProcureFlow Delivery Roadmap

The project has six phases and 32 tracked implementation steps. A phase is complete only after its exit evidence passes.

Current checkpoint: Phase 1 local exit gates have passed. The hosted GitHub Actions workflow is configured; running it requires a GitHub remote.

| Phase | Steps | Scope | Exit gate |
| --- | --- | --- | --- |
| 1. Foundation | 1-5 | Scope, workflows, architecture, schema/API draft, starter repo, PostgreSQL, CI baseline. | Clean checkout builds; schema and health setup are repeatable. |
| 2. Identity and catalogue | 6-10 | Login/session, roles, vendors, products, validation and search. | Role and catalogue tests pass; SKU constraint works. |
| 3. Requests and approvals | 11-15 | Draft requests, lines, submission, decisions, audit, concurrency. | Valid request/approval path works; bad roles/states are rejected. |
| 4. Orders and inventory | 16-21 | Approved demand to PO, send, partial receipt, ledger, idempotency. | Duplicate/concurrent receiving cannot overstate stock. |
| 5. Reports and notifications | 22-26 | Dashboard, PDFs, outbox retries, activity, responsive UI. | Report/PDF correct; email failure does not break business state. |
| 6. Hardening and portfolio | 27-32 | Security, tests, performance, demo seed, deployment and interview prep. | Full checks pass; secrets and real data are absent. |

## Phase 1 step checklist

1. Confirm MVP and non-goals.
2. Fix actor roles and authorization boundaries.
3. Define request, approval, PO, receipt, and stock invariants.
4. Review architecture, data model, and API outline.
5. Set up Java/Node/Docker prerequisites, starter projects, migrations, CI, and health check.

## Quality gates by phase

- Requirements and diagrams reviewed before feature code.
- Every write path has validation, authorization, and state checks.
- Integration tests use PostgreSQL for constraints and transaction behavior.
- Critical user flows get browser-level coverage.
- Every database schema change is a committed migration tested on an empty database.
- Final release checks include dependency audit, production build, health probe, and secret scan.
