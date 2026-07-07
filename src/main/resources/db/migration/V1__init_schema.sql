-- ============================================================================
-- V1: Core schema - roles, users, user_roles, GST state codes
-- All timestamps are stored in UTC (TIMESTAMPTZ), displayed in IST at the app layer.
-- ============================================================================

CREATE TABLE roles (
    id              BIGSERIAL PRIMARY KEY,
    name            VARCHAR(30) NOT NULL UNIQUE,
    description     VARCHAR(255),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE users (
    id                      BIGSERIAL PRIMARY KEY,
    username                VARCHAR(50) NOT NULL UNIQUE,
    password_hash           VARCHAR(100) NOT NULL,
    full_name               VARCHAR(150) NOT NULL,
    email                   VARCHAR(150),
    phone                   VARCHAR(20),
    enabled                 BOOLEAN NOT NULL DEFAULT true,
    account_non_locked      BOOLEAN NOT NULL DEFAULT true,
    failed_login_attempts   INTEGER NOT NULL DEFAULT 0,
    is_deleted              BOOLEAN NOT NULL DEFAULT false,
    created_by              VARCHAR(50),
    created_at              TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by              VARCHAR(50),
    updated_at              TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX ux_users_username ON users (username) WHERE is_deleted = false;

CREATE TABLE user_roles (
    user_id     BIGINT NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    role_id     BIGINT NOT NULL REFERENCES roles (id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

CREATE INDEX ix_user_roles_role_id ON user_roles (role_id);

-- Indian state codes, used later for GST place-of-supply / CGST+SGST vs IGST logic.
CREATE TABLE state_codes (
    gst_state_code  VARCHAR(2) PRIMARY KEY,
    state_name      VARCHAR(100) NOT NULL UNIQUE
);

-- Generic audit log for sensitive / financial actions (invoice create, payment, salary settlement, etc.)
-- Populated by the application service layer, not by triggers, so it can capture business context.
CREATE TABLE audit_log (
    id              BIGSERIAL PRIMARY KEY,
    entity_type     VARCHAR(100) NOT NULL,
    entity_id       BIGINT,
    action          VARCHAR(50) NOT NULL,
    performed_by    VARCHAR(50) NOT NULL,
    performed_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    details         TEXT
);

CREATE INDEX ix_audit_log_entity ON audit_log (entity_type, entity_id);
CREATE INDEX ix_audit_log_performed_at ON audit_log (performed_at);
