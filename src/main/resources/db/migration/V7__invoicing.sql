-- ============================================================================
-- V7: Company settings, invoices, invoice line items, payments
-- ============================================================================

-- Singleton row (id is always 1) holding the letterhead/bank details used on generated PDFs.
CREATE TABLE company_settings (
    id                          BIGINT PRIMARY KEY CHECK (id = 1),
    company_name                VARCHAR(200) NOT NULL,
    address                     VARCHAR(300),
    gstin                       VARCHAR(15),
    state_code                  VARCHAR(2) REFERENCES state_codes (gst_state_code),
    bank_name                   VARCHAR(150),
    bank_account_number         VARCHAR(30),
    bank_ifsc                   VARCHAR(15),
    logo_path                   VARCHAR(500),
    default_gst_rate_percent    NUMERIC(5,2) NOT NULL DEFAULT 5.00,
    updated_by                  VARCHAR(50),
    updated_at                  TIMESTAMPTZ NOT NULL DEFAULT now()
);

INSERT INTO company_settings (id, company_name, address, default_gst_rate_percent, updated_by)
VALUES (1, 'Your Company Name', 'Update this address in Settings', 5.00, 'system');

-- Backs the gap-free, financial-year-scoped invoice numbering (Apr-Mar). A row per FY
-- is locked with SELECT ... FOR UPDATE and incremented in the same transaction as the
-- invoice insert, unlike the plain sequence used for trip LR numbers - invoice numbers
-- are a GST legal document and must never have gaps or duplicates.
CREATE TABLE invoice_sequences (
    financial_year  VARCHAR(7) PRIMARY KEY,
    last_number     BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE invoices (
    id                  BIGSERIAL PRIMARY KEY,
    invoice_number      VARCHAR(30) NOT NULL,
    customer_id         BIGINT NOT NULL REFERENCES customers (id),
    invoice_date        DATE NOT NULL,
    due_date            DATE NOT NULL,
    place_of_supply     VARCHAR(2) REFERENCES state_codes (gst_state_code),
    rcm_applicable      BOOLEAN NOT NULL DEFAULT false,
    subtotal_amount     NUMERIC(12,2) NOT NULL,
    cgst_amount         NUMERIC(12,2) NOT NULL DEFAULT 0,
    sgst_amount         NUMERIC(12,2) NOT NULL DEFAULT 0,
    igst_amount         NUMERIC(12,2) NOT NULL DEFAULT 0,
    total_amount        NUMERIC(12,2) NOT NULL,
    status              VARCHAR(20) NOT NULL DEFAULT 'DRAFT'
                        CHECK (status IN ('DRAFT', 'SENT', 'PARTIALLY_PAID', 'PAID', 'OVERDUE')),
    version             BIGINT NOT NULL DEFAULT 0,
    is_deleted          BOOLEAN NOT NULL DEFAULT false,
    created_by          VARCHAR(50),
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by          VARCHAR(50),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX ux_invoices_invoice_number ON invoices (invoice_number);
CREATE INDEX ix_invoices_customer_id ON invoices (customer_id);
CREATE INDEX ix_invoices_status ON invoices (status);
CREATE INDEX ix_invoices_invoice_date ON invoices (invoice_date);

-- Line items are immutable snapshots of the trip at billing time (LR no, route, weight,
-- rate, amount) rather than a live join, so a later edit to the trip record can never
-- silently change an already-issued invoice. A trip may be billed on at most one invoice.
CREATE TABLE invoice_line_items (
    id              BIGSERIAL PRIMARY KEY,
    invoice_id      BIGINT NOT NULL REFERENCES invoices (id) ON DELETE CASCADE,
    trip_id         BIGINT NOT NULL REFERENCES trips (id),
    lr_number       VARCHAR(30) NOT NULL,
    route           VARCHAR(400) NOT NULL,
    weight_tons     NUMERIC(10,2),
    rate_amount     NUMERIC(12,2) NOT NULL,
    amount          NUMERIC(12,2) NOT NULL,
    created_by      VARCHAR(50),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by      VARCHAR(50),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (trip_id)
);

CREATE INDEX ix_invoice_line_items_invoice_id ON invoice_line_items (invoice_id);

CREATE TABLE invoice_payments (
    id                  BIGSERIAL PRIMARY KEY,
    invoice_id          BIGINT NOT NULL REFERENCES invoices (id) ON DELETE CASCADE,
    payment_date        DATE NOT NULL,
    amount              NUMERIC(12,2) NOT NULL,
    mode                VARCHAR(20) NOT NULL CHECK (mode IN ('NEFT', 'UPI', 'CASH', 'CHEQUE')),
    tds_amount          NUMERIC(12,2) NOT NULL DEFAULT 0,
    reference_number    VARCHAR(50),
    notes               VARCHAR(300),
    created_by          VARCHAR(50),
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by          VARCHAR(50),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX ix_invoice_payments_invoice_id ON invoice_payments (invoice_id);
