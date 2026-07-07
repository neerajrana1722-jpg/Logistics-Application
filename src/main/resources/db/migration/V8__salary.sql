-- ============================================================================
-- V8: Driver salary structure, advance register, monthly settlements
-- ============================================================================

-- Needed so a PER_KM salary structure has something to multiply against; trips didn't
-- track distance before this phase since no prior feature required it.
ALTER TABLE trips ADD COLUMN distance_km NUMERIC(8,2);

CREATE TABLE driver_salary_structures (
    id                      BIGSERIAL PRIMARY KEY,
    driver_id               BIGINT NOT NULL REFERENCES drivers (id) ON DELETE CASCADE,
    salary_type             VARCHAR(20) NOT NULL
                            CHECK (salary_type IN ('FIXED_MONTHLY', 'PER_TRIP', 'PER_KM')),
    fixed_monthly_amount    NUMERIC(12,2),
    per_trip_rate           NUMERIC(12,2),
    per_km_rate             NUMERIC(12,2),
    created_by              VARCHAR(50),
    created_at              TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by              VARCHAR(50),
    updated_at              TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (driver_id)
);

CREATE TABLE driver_advances (
    id              BIGSERIAL PRIMARY KEY,
    driver_id       BIGINT NOT NULL REFERENCES drivers (id),
    advance_date    DATE NOT NULL,
    amount          NUMERIC(12,2) NOT NULL,
    reason          VARCHAR(300),
    settled         BOOLEAN NOT NULL DEFAULT false,
    settlement_id   BIGINT,
    is_deleted      BOOLEAN NOT NULL DEFAULT false,
    created_by      VARCHAR(50),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by      VARCHAR(50),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX ix_driver_advances_driver_id ON driver_advances (driver_id);
CREATE INDEX ix_driver_advances_settled ON driver_advances (driver_id, settled) WHERE is_deleted = false;

CREATE TABLE driver_salary_settlements (
    id                  BIGSERIAL PRIMARY KEY,
    driver_id           BIGINT NOT NULL REFERENCES drivers (id),
    period_year         INTEGER NOT NULL,
    period_month        INTEGER NOT NULL CHECK (period_month BETWEEN 1 AND 12),
    base_amount         NUMERIC(12,2) NOT NULL DEFAULT 0,
    bhatta_amount       NUMERIC(12,2) NOT NULL DEFAULT 0,
    advances_deducted   NUMERIC(12,2) NOT NULL DEFAULT 0,
    other_deductions    NUMERIC(12,2) NOT NULL DEFAULT 0,
    net_payable         NUMERIC(12,2) NOT NULL DEFAULT 0,
    status              VARCHAR(20) NOT NULL DEFAULT 'DRAFT'
                        CHECK (status IN ('DRAFT', 'FINALIZED', 'PAID')),
    paid_date           DATE,
    payment_mode        VARCHAR(20),
    is_deleted          BOOLEAN NOT NULL DEFAULT false,
    created_by          VARCHAR(50),
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by          VARCHAR(50),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (driver_id, period_year, period_month)
);

ALTER TABLE driver_advances
    ADD CONSTRAINT fk_driver_advances_settlement
    FOREIGN KEY (settlement_id) REFERENCES driver_salary_settlements (id);

CREATE INDEX ix_driver_salary_settlements_driver_id ON driver_salary_settlements (driver_id);
