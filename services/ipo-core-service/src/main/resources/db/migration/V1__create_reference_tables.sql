
-- ==================================================
-- IPOFrame Global IPO Intelligence Platform
-- Migration: V1
-- Description: Create global reference tables
-- Database: PostgreSQL 17
-- ==================================================

CREATE TABLE reference.countries (
    country_code VARCHAR(2) PRIMARY KEY,

    country_code_alpha3 VARCHAR(3)
        NOT NULL UNIQUE,

    name VARCHAR(150) NOT NULL,

    region VARCHAR(100),

    is_active BOOLEAN NOT NULL DEFAULT TRUE,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_country_code
        CHECK (country_code ~ '^[A-Z]{2}$'),

    CONSTRAINT chk_country_alpha3
        CHECK (country_code_alpha3 ~ '^[A-Z]{3}$')
);


CREATE TABLE reference.currencies (
    currency_code VARCHAR(3) PRIMARY KEY,

    name VARCHAR(100) NOT NULL,

    symbol VARCHAR(20),

    minor_units SMALLINT,

    is_active BOOLEAN NOT NULL DEFAULT TRUE,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_currency_code
        CHECK (currency_code ~ '^[A-Z]{3}$'),

    CONSTRAINT chk_minor_units
        CHECK (minor_units BETWEEN 0 AND 6)
);


CREATE TABLE reference.exchanges (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    mic VARCHAR(4) NOT NULL UNIQUE,

    name VARCHAR(255) NOT NULL,

    short_name VARCHAR(50),

    country_code VARCHAR(2) NOT NULL
        REFERENCES reference.countries(country_code),

    default_currency_code VARCHAR(3)
        REFERENCES reference.currencies(currency_code),

    timezone VARCHAR(100) NOT NULL,

    website TEXT,

    is_active BOOLEAN NOT NULL DEFAULT TRUE,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_exchange_mic
        CHECK (mic ~ '^[A-Z0-9]{4}$')
);


CREATE INDEX idx_exchanges_country
ON reference.exchanges(country_code);


CREATE INDEX idx_exchanges_currency
ON reference.exchanges(default_currency_code);
