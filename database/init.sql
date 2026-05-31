-- ===================================================================
-- Fire Monitoring System - Database Initialization Script
-- ===================================================================

-- Create database (run as postgres superuser)
-- CREATE DATABASE fire_monitoring;

-- Connect to the database
-- \c fire_monitoring

-- ===== Tables =====

-- Roles table
CREATE TABLE IF NOT EXISTS roles (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255)
);

-- Users table
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    full_name VARCHAR(100),
    phone VARCHAR(20),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP,
    is_active BOOLEAN NOT NULL DEFAULT TRUE
);

-- User-Roles junction table
CREATE TABLE IF NOT EXISTS user_roles (
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role_id BIGINT NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

-- Fire data table
CREATE TABLE IF NOT EXISTS fire_data (
    id BIGSERIAL PRIMARY KEY,
    latitude DECIMAL(10, 6) NOT NULL,
    longitude DECIMAL(10, 6) NOT NULL,
    brightness DECIMAL(10, 2),
    scan DECIMAL(5, 2),
    track DECIMAL(5, 2),
    acq_date DATE NOT NULL,
    acq_time TIME,
    satellite VARCHAR(20),
    instrument VARCHAR(20),
    confidence VARCHAR(10),
    version VARCHAR(10),
    bright_t31 DECIMAL(10, 2),
    frp DECIMAL(10, 2),
    daynight CHAR(1),
    region VARCHAR(100),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Role applications table
CREATE TABLE IF NOT EXISTS role_applications (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    requested_role_id BIGINT NOT NULL REFERENCES roles(id),
    justification TEXT NOT NULL,
    document_path VARCHAR(255),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reviewed_at TIMESTAMP,
    reviewed_by BIGINT REFERENCES users(id),
    admin_comment TEXT
);

-- Incident requests table
CREATE TABLE IF NOT EXISTS incident_requests (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    created_by BIGINT NOT NULL REFERENCES users(id),
    assigned_to BIGINT REFERENCES users(id),
    fire_data_id BIGINT REFERENCES fire_data(id),
    status VARCHAR(20) NOT NULL DEFAULT 'NEW',
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    closed_at TIMESTAMP,
    resolution_notes TEXT
);

-- Videos table
CREATE TABLE IF NOT EXISTS videos (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    video_url VARCHAR(500) NOT NULL,
    thumbnail_url VARCHAR(500),
    duration_seconds INTEGER,
    uploaded_by BIGINT REFERENCES users(id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_public BOOLEAN NOT NULL DEFAULT TRUE
);

-- Audit logs table
CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id),
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(50),
    entity_id BIGINT,
    details TEXT,
    ip_address VARCHAR(45),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ===== Indexes =====

CREATE INDEX IF NOT EXISTS idx_fire_acq_date ON fire_data(acq_date);
CREATE INDEX IF NOT EXISTS idx_fire_confidence ON fire_data(confidence);
CREATE INDEX IF NOT EXISTS idx_fire_instrument ON fire_data(instrument);
CREATE INDEX IF NOT EXISTS idx_fire_coordinates ON fire_data(latitude, longitude);
CREATE INDEX IF NOT EXISTS idx_role_applications_status ON role_applications(status);
CREATE INDEX IF NOT EXISTS idx_incident_requests_status ON incident_requests(status);
CREATE INDEX IF NOT EXISTS idx_audit_logs_created_at ON audit_logs(created_at);

-- ===== Initial Data =====

-- Insert roles
INSERT INTO roles (name, description) VALUES
    ('ROLE_USER', 'Зареєстрований користувач'),
    ('ROLE_RESCUER', 'Рятувальник'),
    ('ROLE_ADMIN', 'Адміністратор')
ON CONFLICT (name) DO NOTHING;

-- Insert admin user (password: admin123)
-- BCrypt hash for 'admin123': $2a$10$N9qo8uLOickgx2ZMRZoMy.MqrqQAj.t1VV/6j/4kYMJo7qJhANKZ2
INSERT INTO users (username, password_hash, email, full_name, created_at, is_active)
VALUES ('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMy.MqrqQAj.t1VV/6j/4kYMJo7qJhANKZ2', 'admin@firemonitor.ua', 'Системний адміністратор', NOW(), true)
ON CONFLICT (username) DO NOTHING;

-- Assign roles to admin
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE u.username = 'admin' AND r.name IN ('ROLE_USER', 'ROLE_ADMIN')
ON CONFLICT DO NOTHING;

COMMIT;
