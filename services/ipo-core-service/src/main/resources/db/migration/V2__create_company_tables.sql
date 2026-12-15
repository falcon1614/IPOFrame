
-- IPOFrame Global IPO Intelligence Platform
-- V2: Global company identity domain

CREATE TABLE core.companies (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    legal_name VARCHAR(500) NOT NULL,
    display_name VARCHAR(255) NOT NULL,

    country_code VARCHAR(2)
        REFERENCES reference.countries(country_code),

    description TEXT,
    website TEXT,
    industry VARCHAR(150),
    sector VARCHAR(150),
    incorporation_date DATE,

    is_active BOOLEAN NOT NULL DEFAULT TRUE,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_company_legal_name
        CHECK (length(trim(legal_name)) > 0),

    CONSTRAINT chk_company_display_name
        CHECK (length(trim(display_name)) > 0)
);


CREATE TABLE core.company_identifiers (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    company_id UUID NOT NULL
        REFERENCES core.companies(id),

    identifier_type VARCHAR(50) NOT NULL,
    identifier_namespace VARCHAR(100) NOT NULL,
    identifier_value VARCHAR(255) NOT NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_company_identifier
        UNIQUE (
            identifier_type,
            identifier_namespace,
            identifier_value
        ),

    CONSTRAINT chk_identifier_value
        CHECK (length(trim(identifier_value)) > 0),

    CONSTRAINT chk_identifier_type
        CHECK (length(trim(identifier_type)) > 0),

    CONSTRAINT chk_identifier_namespace
        CHECK (length(trim(identifier_namespace)) > 0)
);


CREATE TABLE core.company_aliases (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    company_id UUID NOT NULL
        REFERENCES core.companies(id),

    alias_name VARCHAR(500) NOT NULL,

    alias_type VARCHAR(30) NOT NULL DEFAULT 'OTHER',

    language_tag VARCHAR(35),

    valid_from DATE,
    valid_to DATE,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_alias_name
        CHECK (length(trim(alias_name)) > 0),

    CONSTRAINT chk_alias_type
        CHECK (alias_type IN (
            'TRADE_NAME',
            'FORMER_NAME',
            'SHORT_NAME',
            'TRANSLATED_NAME',
            'OTHER'
        )),

    CONSTRAINT chk_alias_validity
        CHECK (valid_to >= valid_from)
);


CREATE INDEX idx_companies_country
ON core.companies(country_code);

CREATE INDEX idx_companies_industry
ON core.companies(industry);

CREATE INDEX idx_companies_legal_name
ON core.companies(lower(legal_name));

CREATE INDEX idx_company_identifiers_company
ON core.company_identifiers(company_id);

CREATE INDEX idx_company_aliases_company
ON core.company_aliases(company_id);

CREATE INDEX idx_company_aliases_name
ON core.company_aliases(lower(alias_name));

