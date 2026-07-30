-- Initial schema for GiveFlow (used by the 'prod' profile via Flyway).
-- The 'dev' profile uses H2 with hibernate.ddl-auto=update instead;
-- DataSeeder.java seeds NGO catalog data identically on both profiles.

CREATE TABLE users (
    id UUID PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    updated_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE ngos (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    category VARCHAR(80),
    cause VARCHAR(150),
    description VARCHAR(2000),
    tagline VARCHAR(200),
    city VARCHAR(100),
    emoji VARCHAR(10),
    color VARCHAR(20),
    goal_amount NUMERIC(14, 2) NOT NULL,
    raised_amount NUMERIC(14, 2) NOT NULL DEFAULT 0,
    sec80g_code VARCHAR(60),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    updated_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE donations (
    id UUID PRIMARY KEY,
    amount NUMERIC(14, 2) NOT NULL,
    donor_name VARCHAR(150) NOT NULL,
    donor_email VARCHAR(150),
    payment_method VARCHAR(30),
    pan_number VARCHAR(20),
    receipt_no VARCHAR(40) NOT NULL UNIQUE,
    ngo_id BIGINT NOT NULL REFERENCES ngos(id) ON DELETE CASCADE,
    donor_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    updated_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_ngos_active ON ngos(active);
CREATE INDEX idx_donations_ngo_id ON donations(ngo_id);
CREATE INDEX idx_donations_donor_id ON donations(donor_id);
CREATE INDEX idx_donations_receipt_no ON donations(receipt_no);
