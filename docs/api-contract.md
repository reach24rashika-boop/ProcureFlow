# API Contract Outline

All JSON API routes are under `/api/v1`. Request and response DTOs are explicit and separate from persistence entities. Cookie-authenticated mutations require CSRF protection. List APIs enforce bounded pagination.

| Method and path | Operation | Main role |
| --- | --- | --- |
| GET `/auth/csrf` | Obtain a session-bound CSRF token | Public |
| POST `/auth/login` | Create a session | Public, CSRF protected, rate limited |
| GET `/auth/me` | Return current user and roles | Authenticated |
| POST `/auth/logout` | Revoke current session | Authenticated, CSRF protected |
| GET `/users` | Search users | Admin |
| POST `/users` | Create a user and role assignments | Admin |
| PATCH `/users/{id}` | Change roles or deactivate | Admin |
| GET `/products` | Search products | Authenticated |
| POST `/products` | Create product | Admin |
| PATCH `/products/{id}` | Update/deactivate product | Admin |
| GET `/vendors` | Search vendors | Buyer/admin |
| POST `/vendors` | Create vendor | Buyer/admin |
| PATCH `/vendors/{id}` | Update/deactivate vendor | Buyer/admin |
| POST `/purchase-requests` | Create a draft with one or more product lines | Requester/admin |
| GET `/purchase-requests` | List own requests, or all requests for approver/admin | Role-scoped |
| GET `/purchase-requests/{id}` | Get request, decision, and audit history | Owner/approver/admin; other roles receive 404 |
| PATCH `/purchase-requests/{id}` | Replace draft fields and lines with current version | Request owner/admin |
| POST `/purchase-requests/{id}/submit` | Submit a non-empty current draft | Requester/admin |
| POST `/purchase-requests/{id}/decision` | Approve/reject a submitted request with current version | Approver/admin, never the requester |
| POST `/purchase-orders` | Create from approved request | Buyer/admin |
| POST `/purchase-orders/{id}/send` | Mark sent and queue notification | Buyer/admin |
| POST `/purchase-orders/{id}/receipts` | Record partial/full receipt | Receiver/admin |
| GET `/inventory/movements` | Search stock history | Authorized viewer |
| GET `/reports/stock` | Current stock and reorder view | Authorized user |
| GET `/actuator/health` | Operational health | Deployment probe; no sensitive detail |

## Response behavior

Use `400` for invalid request shape/field validation, `401` for no valid session, `403` for insufficient permission, `404` for an unavailable or out-of-scope resource, `409` for invalid state/version conflict/idempotency collision, and `5xx` for unexpected server failure. Error bodies expose a stable code, safe message, and correlation ID, never stack traces or SQL.

## Representative request examples

Create a draft request:

```json
{
  "title": "Replace packing station scanners",
  "reason": "Two devices failed during the morning shift.",
  "lines": [
    { "productId": "product-id", "quantity": 2, "estimatedUnitPriceMinor": 12900 }
  ]
}
```

Record a partial receipt. The idempotency key is sent in a header and remains stable if the client retries the same delivery:

```http
POST /api/v1/purchase-orders/order-id/receipts
Idempotency-Key: warehouse-delivery-2026-001
Content-Type: application/json
```

```json
{
  "reference": "DELIVERY-2026-001",
  "lines": [
    { "purchaseOrderLineId": "line-id", "acceptedQuantity": 8, "rejectedQuantity": 1 }
  ]
}
```

## API rules

- Never trust user-supplied actor ID, role, calculated totals, current stock, or status transition.
- Use allowlisted sort keys and stable secondary ordering.
- Include current resource version for mutable drafts and reject stale writes with `409`.
- Request transitions are `DRAFT -> SUBMITTED -> APPROVED|REJECTED`; final decisions cannot be changed through the API.
- Request lines retain SKU/name snapshots. Approval decisions and safe audit events are persisted transactionally with each transition.
- Return only fields needed by that screen; avoid leaking internal persistence or provider data.
