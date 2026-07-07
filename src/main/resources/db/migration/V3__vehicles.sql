-- ============================================================================
-- V3: Vehicle master, document tracking, maintenance log
-- ============================================================================

CREATE TABLE vehicles (
    id                  BIGSERIAL PRIMARY KEY,
    registration_number VARCHAR(20) NOT NULL,
    vehicle_type        VARCHAR(20) NOT NULL
                         CHECK (vehicle_type IN ('TRUCK', 'TRAILER', 'CONTAINER', 'PICKUP')),
    capacity_tons       NUMERIC(8,2),
    model               VARCHAR(100),
    manufacture_year    INTEGER,
    chassis_number      VARCHAR(50),
    engine_number       VARCHAR(50),
    owner_type          VARCHAR(20) NOT NULL
                         CHECK (owner_type IN ('OWNED', 'ATTACHED', 'MARKET')),
    status              VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE'
                         CHECK (status IN ('AVAILABLE', 'ON_TRIP', 'UNDER_MAINTENANCE', 'INACTIVE')),
    current_location    VARCHAR(200),
    last_location_at    TIMESTAMPTZ,
    is_deleted          BOOLEAN NOT NULL DEFAULT false,
    created_by          VARCHAR(50),
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by          VARCHAR(50),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX ux_vehicles_registration_number ON vehicles (registration_number) WHERE is_deleted = false;
CREATE INDEX ix_vehicles_status ON vehicles (status) WHERE is_deleted = false;

-- One current row per (vehicle, document_type); renewals overwrite in place so the
-- expiry-alert query only ever needs to look at "the" RC / insurance / fitness / permit / PUC.
CREATE TABLE vehicle_documents (
    id              BIGSERIAL PRIMARY KEY,
    vehicle_id      BIGINT NOT NULL REFERENCES vehicles (id) ON DELETE CASCADE,
    document_type   VARCHAR(20) NOT NULL
                    CHECK (document_type IN ('RC', 'INSURANCE', 'FITNESS', 'PERMIT_NATIONAL', 'PERMIT_STATE', 'PUC')),
    document_number VARCHAR(50),
    issue_date      DATE,
    expiry_date     DATE NOT NULL,
    file_path       VARCHAR(500),
    created_by      VARCHAR(50),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by      VARCHAR(50),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (vehicle_id, document_type)
);

CREATE INDEX ix_vehicle_documents_expiry_date ON vehicle_documents (expiry_date);

CREATE TABLE vehicle_maintenance_log (
    id                BIGSERIAL PRIMARY KEY,
    vehicle_id        BIGINT NOT NULL REFERENCES vehicles (id) ON DELETE CASCADE,
    service_date      DATE NOT NULL,
    odometer_reading  INTEGER,
    cost              NUMERIC(12,2) NOT NULL DEFAULT 0,
    workshop          VARCHAR(150),
    next_service_due  DATE,
    notes             VARCHAR(500),
    created_by        VARCHAR(50),
    created_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by        VARCHAR(50),
    updated_at        TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX ix_vehicle_maintenance_log_vehicle_id ON vehicle_maintenance_log (vehicle_id, service_date);
