
-- ==================================================
-- IPOFrame Global IPO Intelligence Platform
-- V3: Offering, Securities, Listings and Events
-- ==================================================

-- 1. OFFERINGS

CREATE TABLE core.offerings (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    company_id UUID NOT NULL
        REFERENCES core.companies(id),

    offering_type VARCHAR(30) NOT NULL DEFAULT 'IPO',

    status VARCHAR(30) NOT NULL DEFAULT 'ANNOUNCED',

    currency_code VARCHAR(3)
        REFERENCES reference.currencies(currency_code),

    estimated_issue_size NUMERIC(30, 8),
    final_issue_size NUMERIC(30, 8),

    description TEXT,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_offering_company
        UNIQUE (id, company_id),

    CONSTRAINT chk_offering_type
        CHECK (offering_type IN (
            'IPO',
            'FOLLOW_ON',
            'DIRECT_LISTING',
            'OTHER'
        )),

    CONSTRAINT chk_offering_status
        CHECK (status IN (
            'ANNOUNCED',
            'UPCOMING',
            'OPEN',
            'CLOSED',
            'PRICED',
            'COMPLETED',
            'POSTPONED',
            'WITHDRAWN',
            'UNKNOWN'
        )),

    CONSTRAINT chk_estimated_issue_size
        CHECK (estimated_issue_size >= 0),

    CONSTRAINT chk_final_issue_size
        CHECK (final_issue_size >= 0),

    CONSTRAINT chk_offering_amount_currency
        CHECK (
            currency_code IS NOT NULL
            OR (
                estimated_issue_size IS NULL
                AND final_issue_size IS NULL
            )
        )
);


-- 2. SECURITIES

CREATE TABLE core.securities (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    company_id UUID NOT NULL
        REFERENCES core.companies(id),

    security_type VARCHAR(30) NOT NULL,

    security_name VARCHAR(255),
    share_class VARCHAR(100),

    isin VARCHAR(12) UNIQUE,

    face_value NUMERIC(24, 8),

    currency_code VARCHAR(3)
        REFERENCES reference.currencies(currency_code),

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_security_company
        UNIQUE (id, company_id),

    CONSTRAINT chk_security_type
        CHECK (security_type IN (
            'COMMON_STOCK',
            'PREFERRED_STOCK',
            'DEPOSITARY_RECEIPT',
            'UNIT',
            'WARRANT',
            'OTHER'
        )),

    CONSTRAINT chk_security_isin
        CHECK (isin ~ '^[A-Z]{2}[A-Z0-9]{9}[0-9]$'),

    CONSTRAINT chk_face_value
        CHECK (face_value >= 0),

    CONSTRAINT chk_face_value_currency
        CHECK (
            face_value IS NULL
            OR currency_code IS NOT NULL
        )
);


-- 3. OFFERING SECURITIES

CREATE TABLE core.offering_securities (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    offering_id UUID NOT NULL,
    security_id UUID NOT NULL,
    company_id UUID NOT NULL,

    currency_code VARCHAR(3)
        REFERENCES reference.currencies(currency_code),

    price_min NUMERIC(24, 8),
    price_max NUMERIC(24, 8),
    final_offer_price NUMERIC(24, 8),

    primary_quantity NUMERIC(24, 0),
    secondary_quantity NUMERIC(24, 0),

    lot_size BIGINT,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_os_offering
        FOREIGN KEY (offering_id, company_id)
        REFERENCES core.offerings(id, company_id),

    CONSTRAINT fk_os_security
        FOREIGN KEY (security_id, company_id)
        REFERENCES core.securities(id, company_id),

    CONSTRAINT uq_offering_security
        UNIQUE (offering_id, security_id),

    CONSTRAINT uq_os_listing_reference
        UNIQUE (id, offering_id, security_id),

    CONSTRAINT chk_price_min
        CHECK (price_min >= 0),

    CONSTRAINT chk_price_max
        CHECK (price_max >= 0),

    CONSTRAINT chk_price_range
        CHECK (price_min <= price_max),

    CONSTRAINT chk_final_offer_price
        CHECK (final_offer_price >= 0),

    CONSTRAINT chk_primary_quantity
        CHECK (primary_quantity >= 0),

    CONSTRAINT chk_secondary_quantity
        CHECK (secondary_quantity >= 0),

    CONSTRAINT chk_lot_size
        CHECK (lot_size > 0),

    CONSTRAINT chk_offer_price_currency
        CHECK (
            currency_code IS NOT NULL
            OR (
                price_min IS NULL
                AND price_max IS NULL
                AND final_offer_price IS NULL
            )
        )
);


-- 4. LISTINGS

CREATE TABLE core.listings (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    offering_security_id UUID NOT NULL,
    offering_id UUID NOT NULL,
    security_id UUID NOT NULL,

    exchange_id UUID NOT NULL
        REFERENCES reference.exchanges(id),

    ticker VARCHAR(50),

    currency_code VARCHAR(3)
        REFERENCES reference.currencies(currency_code),

    listing_status VARCHAR(30) NOT NULL
        DEFAULT 'EXPECTED',

    expected_listing_date DATE,
    actual_listing_date DATE,

    listing_price NUMERIC(24, 8),

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_listing_offering_security
        FOREIGN KEY (
            offering_security_id,
            offering_id,
            security_id
        )
        REFERENCES core.offering_securities(
            id,
            offering_id,
            security_id
        ),

    CONSTRAINT uq_listing_offering
        UNIQUE (id, offering_id),

    CONSTRAINT uq_offering_security_exchange
        UNIQUE (offering_security_id, exchange_id),

    CONSTRAINT chk_listing_status
        CHECK (listing_status IN (
            'EXPECTED',
            'LISTED',
            'POSTPONED',
            'CANCELLED',
            'UNKNOWN'
        )),

    CONSTRAINT chk_listing_price
        CHECK (listing_price >= 0),

    CONSTRAINT chk_listing_price_currency
        CHECK (
            listing_price IS NULL
            OR currency_code IS NOT NULL
        )
);


-- 5. OFFERING EVENTS

CREATE TABLE core.offering_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    offering_id UUID NOT NULL
        REFERENCES core.offerings(id),

    listing_id UUID,

    event_type VARCHAR(50) NOT NULL,

    event_date DATE,
    event_at TIMESTAMPTZ,
    event_timezone VARCHAR(100),

    event_status VARCHAR(30) NOT NULL
        DEFAULT 'EXPECTED',

    description TEXT,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_event_listing_offering
        FOREIGN KEY (listing_id, offering_id)
        REFERENCES core.listings(id, offering_id),

    CONSTRAINT chk_event_time
        CHECK (
            event_date IS NOT NULL
            OR event_at IS NOT NULL
        ),

    CONSTRAINT chk_event_type
        CHECK (length(trim(event_type)) > 0),

    CONSTRAINT chk_event_status
        CHECK (event_status IN (
            'EXPECTED',
            'CONFIRMED',
            'COMPLETED',
            'POSTPONED',
            'CANCELLED'
        ))
);


-- 6. INDEXES

CREATE INDEX idx_offerings_company
ON core.offerings(company_id);

CREATE INDEX idx_offerings_status
ON core.offerings(status);

CREATE INDEX idx_securities_company
ON core.securities(company_id);

CREATE INDEX idx_os_security
ON core.offering_securities(security_id);

CREATE INDEX idx_os_offering_company
ON core.offering_securities(offering_id, company_id);

CREATE INDEX idx_os_security_company
ON core.offering_securities(security_id, company_id);

CREATE INDEX idx_listings_offering
ON core.listings(offering_id);

CREATE INDEX idx_listings_security
ON core.listings(security_id);

CREATE INDEX idx_listings_exchange
ON core.listings(exchange_id);

CREATE INDEX idx_listings_expected_date
ON core.listings(expected_listing_date);

CREATE INDEX idx_events_offering
ON core.offering_events(offering_id);

CREATE INDEX idx_events_listing
ON core.offering_events(listing_id);

CREATE INDEX idx_events_date
ON core.offering_events(event_date);

CREATE INDEX idx_events_timestamp
ON core.offering_events(event_at);

