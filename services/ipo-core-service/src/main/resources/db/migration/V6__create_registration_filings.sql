
CREATE TABLE core.registration_filings (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    source_id UUID NOT NULL
        REFERENCES reference.data_sources(id),

    external_record_id VARCHAR(255) NOT NULL,

    company_name VARCHAR(500) NOT NULL,

    issuer_identifier VARCHAR(100) NOT NULL,

    filing_type VARCHAR(30) NOT NULL,

    filing_date DATE NOT NULL,

    source_url TEXT NOT NULL,

    source_jurisdiction VARCHAR(2)
        REFERENCES reference.countries(country_code),

    raw_content_hash VARCHAR(64) NOT NULL,

    review_status VARCHAR(30) NOT NULL
        DEFAULT 'UNREVIEWED',

    offering_id UUID
        REFERENCES core.offerings(id),

    first_seen_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    last_seen_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_registration_filing
        UNIQUE (source_id, external_record_id),

    CONSTRAINT chk_registration_review_status
        CHECK (
            review_status IN (
                'UNREVIEWED',
                'IPO_CANDIDATE',
                'CONFIRMED',
                'REJECTED'
            )
        ),

    CONSTRAINT chk_registration_hash
        CHECK (
            raw_content_hash ~ '^[a-f0-9]{64}$'
        ),

    CONSTRAINT chk_confirmed_offering
        CHECK (
            review_status <> 'CONFIRMED'
            OR offering_id IS NOT NULL
        )
);

CREATE INDEX idx_registration_filings_date
    ON core.registration_filings(filing_date DESC);

CREATE INDEX idx_registration_filings_issuer
    ON core.registration_filings(issuer_identifier);

CREATE INDEX idx_registration_filings_review
    ON core.registration_filings(review_status);

CREATE TRIGGER trg_registration_filing_audit
AFTER INSERT OR UPDATE OR DELETE
ON core.registration_filings
FOR EACH ROW
EXECUTE FUNCTION audit.log_row_change();

