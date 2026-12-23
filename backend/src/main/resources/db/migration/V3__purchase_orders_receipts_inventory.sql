CREATE TABLE purchase_orders (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    order_number VARCHAR(32) NOT NULL UNIQUE,
    request_id UUID NOT NULL UNIQUE REFERENCES purchase_requests(id),
    vendor_id UUID NOT NULL REFERENCES vendors(id),
    status VARCHAR(24) NOT NULL DEFAULT 'DRAFT' CHECK(status IN ('DRAFT','SENT','PARTIALLY_RECEIVED','RECEIVED')),
    created_by UUID NOT NULL REFERENCES app_users(id),
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    sent_at TIMESTAMPTZ
);
CREATE INDEX purchase_orders_vendor_status_idx ON purchase_orders(vendor_id,status,created_at DESC);

CREATE TABLE purchase_order_lines (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    purchase_order_id UUID NOT NULL REFERENCES purchase_orders(id) ON DELETE CASCADE,
    request_line_id UUID NOT NULL REFERENCES purchase_request_lines(id),
    product_id UUID NOT NULL REFERENCES products(id),
    sku_snapshot VARCHAR(64) NOT NULL,
    product_name_snapshot VARCHAR(120) NOT NULL,
    unit_snapshot VARCHAR(24) NOT NULL,
    ordered_quantity BIGINT NOT NULL CHECK(ordered_quantity > 0 AND ordered_quantity <= 1000000),
    unit_price_minor BIGINT NOT NULL CHECK(unit_price_minor >= 0 AND unit_price_minor <= 1000000000000),
    UNIQUE(purchase_order_id,request_line_id)
);
CREATE INDEX purchase_order_lines_product_idx ON purchase_order_lines(product_id);

CREATE TABLE receipts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    purchase_order_id UUID NOT NULL REFERENCES purchase_orders(id),
    idempotency_key VARCHAR(120) NOT NULL UNIQUE,
    payload_hash CHAR(64) NOT NULL,
    reference VARCHAR(120),
    received_by UUID NOT NULL REFERENCES app_users(id),
    received_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX receipts_order_time_idx ON receipts(purchase_order_id,received_at);
CREATE TABLE receipt_lines (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    receipt_id UUID NOT NULL REFERENCES receipts(id) ON DELETE CASCADE,
    purchase_order_line_id UUID NOT NULL REFERENCES purchase_order_lines(id),
    accepted_quantity BIGINT NOT NULL CHECK(accepted_quantity >= 0),
    rejected_quantity BIGINT NOT NULL CHECK(rejected_quantity >= 0),
    CHECK(accepted_quantity + rejected_quantity > 0),
    UNIQUE(receipt_id,purchase_order_line_id)
);

CREATE TABLE stock_movements (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    product_id UUID NOT NULL REFERENCES products(id),
    delta BIGINT NOT NULL CHECK(delta <> 0),
    source_type VARCHAR(24) NOT NULL CHECK(source_type IN ('RECEIPT','ADJUSTMENT')),
    source_id UUID NOT NULL,
    actor_id UUID NOT NULL REFERENCES app_users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE UNIQUE INDEX stock_movements_receipt_unique_idx ON stock_movements(source_id,product_id) WHERE source_type='RECEIPT';
CREATE INDEX stock_movements_product_time_idx ON stock_movements(product_id,created_at DESC);

CREATE TABLE notification_outbox (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    event_key VARCHAR(160) NOT NULL UNIQUE,
    event_type VARCHAR(40) NOT NULL,
    aggregate_id UUID NOT NULL,
    recipient VARCHAR(320) NOT NULL,
    payload JSONB NOT NULL,
    state VARCHAR(16) NOT NULL DEFAULT 'PENDING' CHECK(state IN ('PENDING','PROCESSING','SENT','FAILED')),
    attempts INTEGER NOT NULL DEFAULT 0 CHECK(attempts >= 0),
    next_attempt_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    last_error_code VARCHAR(80),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    sent_at TIMESTAMPTZ
);
CREATE INDEX notification_outbox_due_idx ON notification_outbox(state,next_attempt_at) WHERE state IN ('PENDING','FAILED');
