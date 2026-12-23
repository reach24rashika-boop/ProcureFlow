# Data Model

Phases 1-3 are implemented as Flyway migrations. The remaining purchase order, receipt, stock movement, and notification tables are planned for later phases.

| Entity | Important attributes | Rules |
| --- | --- | --- |
| AppUser | id, email, passwordHash, active | Unique normalized email; store a password hash only. |
| RoleAssignment | userId, role, scope | User may have one or more explicitly scoped roles. |
| Vendor | id, name, email, active | Deactivate instead of deleting when referenced by orders. |
| Product | id, sku, name, unit, onHand, reorderPoint, version, active | SKU unique; non-negative current balance; optimistic version. |
| PurchaseRequest | id, requesterId, status, reason, version, timestamps | State transitions controlled by service. |
| PurchaseRequestLine | requestId, productId, quantity, estimateMinor | Positive quantity; preserve request line history. |
| ApprovalDecision | requestId, approverId, decision, comment, decidedAt | Append-only; one valid decision per approval assignment/revision. |
| PurchaseOrder | id, number, vendorId, requestId, status, expectedAt | Unique order number; reference approved demand. |
| PurchaseOrderLine | orderId, productId, orderedQty, unitPriceMinor | Snapshot product name/SKU and unit price at order time. |
| Receipt | id, orderId, reference, idempotencyKey, receivedAt, actorId | Idempotency key unique; preserve every partial delivery. |
| ReceiptLine | receiptId, orderLineId, acceptedQty, rejectedQty | Non-negative quantities; accepted + rejected cannot exceed received. |
| StockMovement | productId, delta, sourceType, sourceId, actorId, createdAt | Append-only; source links to receipt/adjustment; delta is non-zero. |
| AuditEvent | actorId, entityType, entityId, action, safeSummary, createdAt | No secrets; restricted update/delete. |
| NotificationOutbox | eventKey, recipient, state, attempts, nextAttemptAt | Unique event key; retry state and last safe error code. |

## Relationships

- One purchase request has many request lines and approval decisions.
- One purchase order has many order lines and receipts.
- One receipt has many receipt lines.
- A receipt line references one purchase order line.
- One product has many request lines, order lines, and stock movements.
- Every stock movement references its business source and actor.

## Integrity and concurrency notes

- Use database foreign keys and CHECK constraints for basic referential and numeric validity.
- Use `@Version`/version columns or conditional updates for concurrent edits.
- Receiving must lock or conditionally update outstanding quantity inside a transaction.
- Use integer minor units for money or an explicitly configured fixed precision. Never use binary floating point.
- Update receipt, stock movements, product balance, order state, audit event, and outbox intent atomically where applicable.
- Reconciliation query: product on-hand should equal the opening balance plus the sum of all posted stock movements.

## Schema changes

Create sequential Flyway migrations, run them against a clean PostgreSQL database, and test upgrade from the prior schema. Do not use destructive schema auto-update in shared environments.
