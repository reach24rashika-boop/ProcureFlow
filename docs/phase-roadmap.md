# ProcureFlow Delivery Roadmap

The project has six phases and 32 tracked implementation steps. A phase is complete only after its exit evidence passes.

Current checkpoint: Phases 1-6 implementation and local exit gates have passed. PostgreSQL tests use the isolated `procureflow_phase3_test` database. Hosted GitHub Actions has not run because this checkout has no GitHub remote. SMTP and hosted production deployment remain environment setup tasks, not locally verified services.

| Phase | Steps | Scope | Exit gate |
| --- | --- | --- | --- |
| 1. Foundation | 1-5 | Scope, workflows, architecture, schema/API draft, starter repo, PostgreSQL, CI baseline. | Clean checkout builds; schema and health setup are repeatable. |
| 2. Identity and catalogue | 6-10 | Login/session, roles, vendors, products, validation and search. | Role and catalogue tests pass; SKU constraint works. |
| 3. Requests and approvals | 11-15 | Draft requests, lines, submission, decisions, audit, concurrency. | Complete: valid request/approval path works; bad roles/states and stale versions are rejected. |
| 4. Orders and inventory | 16-21 | Approved demand to PO, send, partial receipt, ledger, idempotency. | Duplicate/concurrent receiving cannot overstate stock. |
| 5. Reports and notifications | 22-26 | Dashboard, PDFs, outbox retries, activity, responsive UI. | Report/PDF correct; email failure does not break business state. |
| 6. Hardening and portfolio | 27-32 | Security, tests, performance, demo seed, deployment and interview prep. | Full checks pass; secrets and real data are absent. |

## Phase 1 step checklist

1. Confirm MVP and non-goals.
2. Fix actor roles and authorization boundaries.
3. Define request, approval, PO, receipt, and stock invariants.
4. Review architecture, data model, and API outline.
5. Set up Java/Node/Docker prerequisites, starter projects, migrations, CI, and health check.

## Phase 3 step checklist

11. Add request and line tables with foreign keys, quantity/estimate checks, and product snapshots.
12. Add requester-owned draft create/edit and version checks.
13. Add submission and role-gated approve/reject transitions; prevent self-approval.
14. Persist decision and safe audit entries in the same transaction.
15. Add request/approval screens and PostgreSQL-backed tests for roles, states, ownership, and stale writes.

## Quality gates by phase

- Requirements and diagrams reviewed before feature code.
- Every write path has validation, authorization, and state checks.
- Integration tests use PostgreSQL for constraints and transaction behavior.
- Critical user flows get browser-level coverage.
- Every database schema change is a committed migration tested on an empty database.
- Final release checks include dependency audit, production build, health probe, and secret scan.
