-- ============================================================================
-- V6: Trip module - trips, checkpoints, expenses
-- ============================================================================

-- LR/Bilty numbers are generated from this sequence (formatted as LR000001 in the
-- app layer). A plain sequence is fine here: unlike invoice numbers (Phase 4, a legal
-- GST document that must never have gaps), a dropped/rolled-back trip creation is
-- allowed to burn a number - uniqueness is what matters for LR numbers, not gap-freedom.
CREATE SEQUENCE trip_lr_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE trips (
    id                      BIGSERIAL PRIMARY KEY,
    lr_number               VARCHAR(30) NOT NULL,
    vehicle_id              BIGINT NOT NULL REFERENCES vehicles (id),
    driver_id               BIGINT NOT NULL REFERENCES drivers (id),
    source                  VARCHAR(200) NOT NULL,
    destination             VARCHAR(200) NOT NULL,
    route_via               VARCHAR(500),
    consignor_id            BIGINT NOT NULL REFERENCES customers (id),
    consignee_id            BIGINT NOT NULL REFERENCES customers (id),
    material_description    VARCHAR(300),
    weight_tons             NUMERIC(10,2),
    freight_amount          NUMERIC(12,2) NOT NULL,
    advance_paid            NUMERIC(12,2) NOT NULL DEFAULT 0,
    driver_cost_allocation  NUMERIC(12,2) NOT NULL DEFAULT 0,
    status                  VARCHAR(20) NOT NULL DEFAULT 'PLANNED'
                            CHECK (status IN ('PLANNED', 'IN_TRANSIT', 'DELIVERED', 'POD_RECEIVED', 'CLOSED')),
    pod_file_path           VARCHAR(500),
    trip_date               DATE NOT NULL DEFAULT CURRENT_DATE,
    is_deleted              BOOLEAN NOT NULL DEFAULT false,
    created_by              VARCHAR(50),
    created_at              TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by              VARCHAR(50),
    updated_at              TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX ux_trips_lr_number ON trips (lr_number);
CREATE INDEX ix_trips_trip_date ON trips (trip_date);
CREATE INDEX ix_trips_status ON trips (status);

-- Business rule: a vehicle/driver cannot be on two active (non-closed) trips at once.
-- Enforced atomically at the DB layer, not just in the service, to survive concurrent requests.
CREATE UNIQUE INDEX ux_trips_active_vehicle ON trips (vehicle_id) WHERE status <> 'CLOSED' AND is_deleted = false;
CREATE UNIQUE INDEX ux_trips_active_driver ON trips (driver_id) WHERE status <> 'CLOSED' AND is_deleted = false;

CREATE TABLE trip_checkpoints (
    id              BIGSERIAL PRIMARY KEY,
    trip_id         BIGINT NOT NULL REFERENCES trips (id) ON DELETE CASCADE,
    location        VARCHAR(200) NOT NULL,
    reached_at      TIMESTAMPTZ NOT NULL,
    notes           VARCHAR(300),
    created_by      VARCHAR(50),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by      VARCHAR(50),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX ix_trip_checkpoints_trip_id ON trip_checkpoints (trip_id, reached_at);

CREATE TABLE trip_expenses (
    id                  BIGSERIAL PRIMARY KEY,
    trip_id             BIGINT NOT NULL REFERENCES trips (id) ON DELETE CASCADE,
    expense_type        VARCHAR(20) NOT NULL
                        CHECK (expense_type IN ('DIESEL', 'TOLL', 'DRIVER_BHATTA', 'LOADING_UNLOADING', 'RTO_POLICE', 'MISC')),
    expense_date        DATE NOT NULL,
    amount              NUMERIC(12,2) NOT NULL,
    litres              NUMERIC(8,2),
    pump_name           VARCHAR(150),
    receipt_file_path   VARCHAR(500),
    notes               VARCHAR(300),
    created_by          VARCHAR(50),
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by          VARCHAR(50),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX ix_trip_expenses_trip_id ON trip_expenses (trip_id);
