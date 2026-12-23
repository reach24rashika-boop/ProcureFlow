CREATE TABLE purchase_requests (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    requester_id UUID NOT NULL REFERENCES app_users(id),
    title VARCHAR(160) NOT NULL,
    reason VARCHAR(2000) NOT NULL,
    status VARCHAR(16) NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT','SUBMITTED','APPROVED','REJECTED')),
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    submitted_at TIMESTAMPTZ,
    CHECK ((status = 'DRAFT' AND submitted_at IS NULL) OR (status <> 'DRAFT' AND submitted_at IS NOT NULL))
);
CREATE INDEX purchase_requests_owner_created_idx ON purchase_requests(requester_id, created_at DESC);
CREATE INDEX purchase_requests_status_created_idx ON purchase_requests(status, created_at DESC);

CREATE TABLE purchase_request_lines (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    request_id UUID NOT NULL REFERENCES purchase_requests(id) ON DELETE CASCADE,
    product_id UUID NOT NULL REFERENCES products(id),
    product_sku_snapshot VARCHAR(64) NOT NULL,
    product_name_snapshot VARCHAR(120) NOT NULL,
    quantity BIGINT NOT NULL CHECK (quantity > 0 AND quantity <= 1000000),
    estimated_unit_price_minor BIGINT NOT NULL CHECK (estimated_unit_price_minor >= 0 AND estimated_unit_price_minor <= 1000000000000),
    UNIQUE(request_id, product_id)
);
CREATE INDEX purchase_request_lines_product_idx ON purchase_request_lines(product_id);

CREATE TABLE approval_decisions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    request_id UUID NOT NULL UNIQUE REFERENCES purchase_requests(id),
    approver_id UUID NOT NULL REFERENCES app_users(id),
    decision VARCHAR(8) NOT NULL CHECK (decision IN ('APPROVE','REJECT')),
    comment VARCHAR(1000),
    decided_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX approval_decisions_approver_idx ON approval_decisions(approver_id, decided_at DESC);

CREATE TABLE audit_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    actor_id UUID NOT NULL REFERENCES app_users(id),
    entity_type VARCHAR(40) NOT NULL,
    entity_id UUID NOT NULL,
    action VARCHAR(40) NOT NULL,
    safe_summary VARCHAR(500) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX audit_events_entity_idx ON audit_events(entity_type, entity_id, created_at);
CREATE INDEX audit_events_actor_idx ON audit_events(actor_id, created_at DESC);
