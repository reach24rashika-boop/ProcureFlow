CREATE TABLE app_users (
    id UUID PRIMARY KEY,
    email VARCHAR(320) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE UNIQUE INDEX ux_app_users_email_normalized ON app_users (LOWER(email));

CREATE TABLE app_user_roles (
    user_id UUID NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
    role VARCHAR(32) NOT NULL CHECK (role IN ('ADMIN', 'REQUESTER', 'APPROVER', 'BUYER', 'RECEIVER')),
    PRIMARY KEY (user_id, role)
);

CREATE TABLE vendors (
    id UUID PRIMARY KEY,
    name VARCHAR(160) NOT NULL,
    contact_name VARCHAR(120),
    email VARCHAR(320),
    phone VARCHAR(40),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);
CREATE UNIQUE INDEX ux_vendors_email_normalized ON vendors (LOWER(email)) WHERE email IS NOT NULL;
CREATE INDEX ix_vendors_name_normalized ON vendors (LOWER(name));

CREATE TABLE products (
    id UUID PRIMARY KEY,
    sku VARCHAR(64) NOT NULL,
    name VARCHAR(120) NOT NULL,
    description VARCHAR(1000),
    unit VARCHAR(24) NOT NULL,
    reorder_point BIGINT NOT NULL DEFAULT 0 CHECK (reorder_point >= 0),
    on_hand BIGINT NOT NULL DEFAULT 0 CHECK (on_hand >= 0),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);
CREATE UNIQUE INDEX ux_products_sku_normalized ON products (UPPER(sku));
CREATE INDEX ix_products_name_normalized ON products (LOWER(name));
