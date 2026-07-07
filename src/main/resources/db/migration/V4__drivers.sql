-- ============================================================================
-- V4: Driver master + driver-vehicle assignment history
-- ============================================================================

CREATE TABLE drivers (
    id                      BIGSERIAL PRIMARY KEY,
    name                    VARCHAR(150) NOT NULL,
    phone                   VARCHAR(20) NOT NULL,
    address                 VARCHAR(300),
    license_number          VARCHAR(30) NOT NULL,
    license_expiry          DATE NOT NULL,
    aadhaar_number          VARCHAR(20),
    joining_date            DATE,
    photo_path              VARCHAR(500),
    emergency_contact_name  VARCHAR(150),
    emergency_contact_phone VARCHAR(20),
    status                  VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE'
                            CHECK (status IN ('AVAILABLE', 'ON_TRIP', 'ON_LEAVE', 'INACTIVE')),
    is_deleted              BOOLEAN NOT NULL DEFAULT false,
    created_by              VARCHAR(50),
    created_at              TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by              VARCHAR(50),
    updated_at              TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX ux_drivers_license_number ON drivers (license_number) WHERE is_deleted = false;
CREATE INDEX ix_drivers_status ON drivers (status) WHERE is_deleted = false;
CREATE INDEX ix_drivers_license_expiry ON drivers (license_expiry);

-- Assignment history: which driver has primarily been paired with which vehicle over time.
-- A partial unique index enforces at most one *active* (unassigned_at IS NULL) assignment
-- per vehicle and per driver, independent of trip-level occupancy checks added in Phase 3.
CREATE TABLE driver_vehicle_assignments (
    id              BIGSERIAL PRIMARY KEY,
    driver_id       BIGINT NOT NULL REFERENCES drivers (id) ON DELETE CASCADE,
    vehicle_id      BIGINT NOT NULL REFERENCES vehicles (id) ON DELETE CASCADE,
    assigned_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    unassigned_at   TIMESTAMPTZ,
    created_by      VARCHAR(50),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by      VARCHAR(50),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX ux_dva_active_vehicle ON driver_vehicle_assignments (vehicle_id) WHERE unassigned_at IS NULL;
CREATE UNIQUE INDEX ux_dva_active_driver ON driver_vehicle_assignments (driver_id) WHERE unassigned_at IS NULL;
CREATE INDEX ix_dva_driver_id ON driver_vehicle_assignments (driver_id);
CREATE INDEX ix_dva_vehicle_id ON driver_vehicle_assignments (vehicle_id);
