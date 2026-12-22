# Phase 1 Product Specification

## 1. Product summary

ProcureFlow gives a company one traceable workflow for requesting goods, reviewing and approving demand, issuing purchase orders to suppliers, recording deliveries, and updating inventory. It is an internal operations system for a small or mid-sized business.

## 2. Problem

Small teams often coordinate purchases in spreadsheets, chat, and email. Approval history becomes difficult to find, purchase orders drift from approved requests, partial deliveries are hard to reconcile, and stock totals have no clear explanation. ProcureFlow ties decisions and inventory changes to the documents that caused them.

## 3. Goals

- Make purchase demand and its approval state visible.
- Prevent an unapproved request from becoming a supplier order.
- Record partial receiving and rejected quantities accurately.
- Make every stock change explainable through an append-only movement ledger.
- Demonstrate secure Java/Spring Boot REST API design and a polished React workflow.
- Keep local setup and CI reproducible with migrations and synthetic data.

## 4. Non-goals for the first release

- Accounting, tax calculation, payment processing, or invoice matching.
- Vendor self-service, barcode scanning, multiple warehouses, or stock transfers.
- Kafka, Kubernetes, microservices, or multi-region deployment.
- Real personal, financial, or supplier data in development fixtures.

## 5. Actors and permissions

| Role | Main capabilities |
| --- | --- |
| Administrator | Manage users, roles, vendors, products, and operational settings; access reports. |
| Requester | Create and edit own draft requests, submit them, and view their request history. |
| Approver | Approve or reject pending requests assigned to them; record a reason. |
| Buyer | Create and send purchase orders from approved demand; manage supplier order details. |
| Receiver | Record physical delivery against sent or partially received purchase orders. |

Authorization is enforced on the server for every request. UI visibility is convenience only. The initial release has one company data boundary; user identity is not treated as proof of access to a particular request or order.

## 6. Core workflows

### Request and approval

1. Requester creates a DRAFT request with a reason and one or more product lines.
2. Requester submits it; required fields and active product state are validated.
3. Request moves to PENDING_APPROVAL and appears in an approver queue.
4. Approver approves or rejects it with a comment. Actor, timestamp, and decision are preserved.
5. Approved demand becomes eligible for purchase order creation. Rejected demand cannot be ordered.

### Purchase order and receiving

1. Buyer creates a DRAFT purchase order from approved quantities and selects a vendor.
2. Server snapshots unit prices and calculates totals; it does not trust client totals.
3. Buyer sends the order. Its state becomes SENT and a notification event is queued.
4. Receiver can record one or more deliveries, including accepted and rejected quantities.
5. Each accepted quantity posts one inventory movement in the same transaction as the receipt.
6. Order moves through PARTIALLY_RECEIVED to RECEIVED, or is cancelled with a reason.

## 7. Business invariants

- Product SKU is unique and inactive products cannot be added to new requests.
- Request line quantity is greater than zero; request has a reason and at least one line before submission.
- Only an authorized approver may decide a pending request.
- A purchase order can originate only from approved demand.
- Receipt quantity must be positive and cannot exceed the outstanding ordered quantity unless a future explicit over-receipt permission is approved.
- Duplicate delivery submissions are idempotent and must not post stock twice.
- Stock movement history is append-only. Corrections use a compensating movement.
- Receipt, movement, and balance projection update atomically.
- Email provider failure must not roll back an otherwise valid purchase order transition.

## 8. Initial acceptance criteria

- A fresh local setup can start PostgreSQL and apply all committed migrations.
- Backend health reports app/database readiness without exposing connection details.
- Frontend can load the application and show an accessible navigation shell.
- CI runs frontend build/tests and backend tests on a clean checkout.
- No real credentials or personal/supplier data are committed.

## 9. UX requirements

- Shared navigation shows Dashboard, Requests, Purchase Orders, Inventory, Vendors, and Products according to permission.
- Every workflow page shows the current state and the next valid action.
- Forms have labels, inline errors, keyboard focus, and useful empty/loading/success states.
- Quantities always show a unit; prices show a currency.
- Receiving confirmation summarizes accepted and rejected quantities before posting.
- Stale edits show a clear conflict message and preserve user-entered content where possible.

## 10. Risks to manage

- Concurrent receiving can overstate stock unless outstanding quantities are checked atomically.
- Storing a balance without a ledger makes inventory changes unexplainable; both must be updated in one transaction.
- Role checks alone do not prove access to an individual request or purchase order.
- Email sends can fail or time out; use a durable outbox and safe retries.
- Spring Boot 4 has newer starter naming and package changes; use its official current docs and lock tested dependency versions.

## 11. Out of scope until evidence requires it

Multi-warehouse allocation, purchase forecasting, vendor portal, accounting integration, payment handling, and distributed services remain deferred. Revisit them only after the core request-to-stock workflow is working and tested.
