-- Users table
CREATE TABLE users (
    id          BIGSERIAL PRIMARY KEY,
    email       VARCHAR(255) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    full_name   VARCHAR(255) NOT NULL,
    role        VARCHAR(50)  NOT NULL DEFAULT 'ENGINEER',
    avatar_url  VARCHAR(500),
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- Incidents table
CREATE TABLE incidents (
    id              BIGSERIAL PRIMARY KEY,
    title           VARCHAR(255) NOT NULL,
    description     TEXT,
    status          VARCHAR(50)  NOT NULL DEFAULT 'OPEN',
    priority        VARCHAR(50)  NOT NULL DEFAULT 'MEDIUM',
    severity        VARCHAR(50)  NOT NULL DEFAULT 'SEV3',
    assigned_to_id  BIGINT       REFERENCES users(id),
    created_by_id   BIGINT       NOT NULL REFERENCES users(id),
    resolved_at     TIMESTAMP,
    sla_deadline    TIMESTAMP,
    tags            TEXT[],
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- Incident timeline / audit log
CREATE TABLE incident_events (
    id          BIGSERIAL PRIMARY KEY,
    incident_id BIGINT       NOT NULL REFERENCES incidents(id) ON DELETE CASCADE,
    user_id     BIGINT       NOT NULL REFERENCES users(id),
    event_type  VARCHAR(50)  NOT NULL,
    field_name  VARCHAR(100),
    old_value   TEXT,
    new_value   TEXT,
    comment     TEXT,
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- Indexes
CREATE INDEX idx_incidents_status ON incidents(status);
CREATE INDEX idx_incidents_priority ON incidents(priority);
CREATE INDEX idx_incidents_assigned_to ON incidents(assigned_to_id);
CREATE INDEX idx_incidents_created_by ON incidents(created_by_id);
CREATE INDEX idx_incident_events_incident ON incident_events(incident_id);
CREATE INDEX idx_incidents_created_at ON incidents(created_at DESC);
