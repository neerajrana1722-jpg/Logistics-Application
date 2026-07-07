-- ============================================================================
-- V5: Customer (consignor/consignee) master + per-route rate master
-- ============================================================================

CREATE TABLE customers (
    id                  BIGSERIAL PRIMARY KEY,
    name                VARCHAR(200) NOT NULL,
    gstin               VARCHAR(15),
    address             VARCHAR(300),
    state_code          VARCHAR(2) REFERENCES state_codes (gst_state_code),
    contact_person      VARCHAR(150),
    contact_phone       VARCHAR(20),
    credit_period_days  INTEGER NOT NULL DEFAULT 0,
    -- Transport sector commonly runs GST under Reverse Charge Mechanism; whether it applies
    -- is a per-customer commercial agreement, so it lives on the master, not on each invoice.
    rcm_applicable      BOOLEAN NOT NULL DEFAULT false,
    is_deleted          BOOLEAN NOT NULL DEFAULT false,
    created_by          VARCHAR(50),
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by          VARCHAR(50),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX ux_customers_gstin ON customers (gstin) WHERE is_deleted = false AND gstin IS NOT NULL;
CREATE INDEX ix_customers_name ON customers (name);

CREATE TABLE customer_route_rates (
    id              BIGSERIAL PRIMARY KEY,
    customer_id     BIGINT NOT NULL REFERENCES customers (id) ON DELETE CASCADE,
    source          VARCHAR(150) NOT NULL,
    destination     VARCHAR(150) NOT NULL,
    rate_amount     NUMERIC(12,2) NOT NULL,
    is_deleted      BOOLEAN NOT NULL DEFAULT false,
    created_by      VARCHAR(50),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by      VARCHAR(50),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX ux_customer_route_rates ON customer_route_rates (customer_id, source, destination) WHERE is_deleted = false;
