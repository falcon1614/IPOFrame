
-- ==================================================
-- IPOFrame Global IPO Intelligence Platform
-- V4: Data Provenance, Audit and Timestamp Engineering
-- ==================================================


-- 1. DATA SOURCE REGISTRY

CREATE TABLE reference.data_sources (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    source_code VARCHAR(100) NOT NULL UNIQUE,
    source_name VARCHAR(255) NOT NULL,

    source_type VARCHAR(40) NOT NULL,

    country_code VARCHAR(2)
        REFERENCES reference.countries(country_code),

    website_url TEXT,

    is_official BOOLEAN NOT NULL DEFAULT FALSE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,

    license_reference TEXT,

    metadata JSONB NOT NULL DEFAULT '{}'::JSONB,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_source_type
        CHECK (source_type IN (
            'REGULATOR',
            'EXCHANGE',
            'ISSUER',
            'DATA_VENDOR',
            'NEWS',
            'UNOFFICIAL',
            'OTHER'
        )),

    CONSTRAINT chk_source_code
        CHECK (length(trim(source_code)) > 0),

    CONSTRAINT chk_source_metadata
        CHECK (jsonb_typeof(metadata) = 'object')
);


-- 2. ORIGINAL SOURCE RECORDS

CREATE TABLE audit.source_records (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    source_id UUID NOT NULL
        REFERENCES reference.data_sources(id),

    external_record_id VARCHAR(255),

    source_url TEXT,

    raw_payload JSONB,

    object_storage_key TEXT,

    content_hash VARCHAR(64),

    published_at TIMESTAMPTZ,
    fetched_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    processing_status VARCHAR(30) NOT NULL
        DEFAULT 'RECEIVED',

    error_message TEXT,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_source_record_content
        CHECK (
            raw_payload IS NOT NULL
            OR object_storage_key IS NOT NULL
        ),

    CONSTRAINT chk_source_record_hash
        CHECK (content_hash ~ '^[a-f0-9]{64}$'),

    CONSTRAINT chk_processing_status
        CHECK (processing_status IN (
            'RECEIVED',
            'VALIDATED',
            'PROCESSED',
            'REJECTED',
            'FAILED'
        ))
);


-- 3. FIELD-LEVEL PROVENANCE

CREATE TABLE audit.field_provenance (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    source_record_id UUID NOT NULL
        REFERENCES audit.source_records(id),

    entity_type VARCHAR(50) NOT NULL,
    entity_id UUID NOT NULL,

    field_name VARCHAR(100) NOT NULL,

    observed_value JSONB NOT NULL,

    verification_status VARCHAR(30) NOT NULL
        DEFAULT 'UNVERIFIED',

    confidence_score NUMERIC(5, 4),

    is_current BOOLEAN NOT NULL DEFAULT FALSE,

    observed_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    verified_at TIMESTAMPTZ,

    notes TEXT,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_provenance_entity_type
        CHECK (entity_type IN (
            'COMPANY',
            'OFFERING',
            'SECURITY',
            'OFFERING_SECURITY',
            'LISTING',
            'OFFERING_EVENT'
        )),

    CONSTRAINT chk_provenance_verification
        CHECK (verification_status IN (
            'UNVERIFIED',
            'VERIFIED',
            'CONFLICTING',
            'REJECTED',
            'ESTIMATED'
        )),

    CONSTRAINT chk_confidence_score
        CHECK (
            confidence_score >= 0
            AND confidence_score <= 1
        ),

    CONSTRAINT chk_provenance_field_name
        CHECK (length(trim(field_name)) > 0),

    CONSTRAINT chk_current_observation
        CHECK (
            NOT is_current
            OR verification_status IN (
                'VERIFIED',
                'ESTIMATED'
            )
        )
);


-- 4. DATABASE CHANGE LOGS

CREATE TABLE audit.change_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    schema_name VARCHAR(100) NOT NULL,
    table_name VARCHAR(100) NOT NULL,

    record_id UUID NOT NULL,

    operation VARCHAR(10) NOT NULL,

    old_data JSONB,
    new_data JSONB,

    changed_by VARCHAR(150) NOT NULL,

    transaction_id BIGINT NOT NULL
        DEFAULT txid_current(),

    changed_at TIMESTAMPTZ NOT NULL
        DEFAULT clock_timestamp(),

    CONSTRAINT chk_audit_operation
        CHECK (operation IN (
            'INSERT',
            'UPDATE',
            'DELETE'
        ))
);


-- 5. INDEXES

CREATE INDEX idx_data_sources_country
ON reference.data_sources(country_code);

CREATE INDEX idx_data_sources_type
ON reference.data_sources(source_type);

CREATE INDEX idx_source_records_source
ON audit.source_records(source_id);

CREATE INDEX idx_source_records_fetched
ON audit.source_records(fetched_at);

CREATE INDEX idx_source_records_status
ON audit.source_records(processing_status);

CREATE INDEX idx_source_records_hash
ON audit.source_records(content_hash);

CREATE INDEX idx_provenance_source_record
ON audit.field_provenance(source_record_id);

CREATE INDEX idx_provenance_entity
ON audit.field_provenance(entity_type, entity_id);

CREATE INDEX idx_provenance_field
ON audit.field_provenance(
    entity_type,
    entity_id,
    field_name
);

CREATE UNIQUE INDEX uq_provenance_current_field
ON audit.field_provenance(
    entity_type,
    entity_id,
    field_name
)
WHERE is_current = TRUE;

CREATE INDEX idx_change_logs_record
ON audit.change_logs(
    schema_name,
    table_name,
    record_id
);

CREATE INDEX idx_change_logs_timestamp
ON audit.change_logs(changed_at);


-- 6. AUTOMATIC UPDATED_AT FUNCTION

CREATE FUNCTION core.set_updated_at()
RETURNS TRIGGER
LANGUAGE plpgsql
SET search_path = pg_catalog
AS $$
BEGIN
    NEW.updated_at := clock_timestamp();
    RETURN NEW;
END;
$$;


-- 7. AUTOMATIC AUDIT FUNCTION

CREATE FUNCTION audit.log_row_change()
RETURNS TRIGGER
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = pg_catalog
AS $$
BEGIN

    IF TG_OP = 'INSERT' THEN

        INSERT INTO audit.change_logs (
            schema_name,
            table_name,
            record_id,
            operation,
            new_data,
            changed_by
        )
        VALUES (
            TG_TABLE_SCHEMA,
            TG_TABLE_NAME,
            NEW.id,
            TG_OP,
            to_jsonb(NEW),
            session_user
        );

        RETURN NEW;

    ELSIF TG_OP = 'UPDATE' THEN

        IF to_jsonb(OLD) IS DISTINCT FROM to_jsonb(NEW) THEN

            INSERT INTO audit.change_logs (
                schema_name,
                table_name,
                record_id,
                operation,
                old_data,
                new_data,
                changed_by
            )
            VALUES (
                TG_TABLE_SCHEMA,
                TG_TABLE_NAME,
                NEW.id,
                TG_OP,
                to_jsonb(OLD),
                to_jsonb(NEW),
                session_user
            );

        END IF;

        RETURN NEW;

    ELSIF TG_OP = 'DELETE' THEN

        INSERT INTO audit.change_logs (
            schema_name,
            table_name,
            record_id,
            operation,
            old_data,
            changed_by
        )
        VALUES (
            TG_TABLE_SCHEMA,
            TG_TABLE_NAME,
            OLD.id,
            TG_OP,
            to_jsonb(OLD),
            session_user
        );

        RETURN OLD;

    END IF;

    RETURN NULL;

END;
$$;


-- Restrict direct execution of audit function

REVOKE ALL
ON FUNCTION audit.log_row_change()
FROM PUBLIC;


-- 8. REGISTER UPDATED_AT TRIGGERS

DO $$
DECLARE
    target_table REGCLASS;
BEGIN

    FOREACH target_table IN ARRAY ARRAY[
        'reference.exchanges'::REGCLASS,
        'reference.data_sources'::REGCLASS,
        'core.companies'::REGCLASS,
        'core.offerings'::REGCLASS,
        'core.securities'::REGCLASS,
        'core.offering_securities'::REGCLASS,
        'core.listings'::REGCLASS,
        'core.offering_events'::REGCLASS
    ]
    LOOP

        EXECUTE format(
            'CREATE TRIGGER trg_set_updated_at
             BEFORE UPDATE ON %s
             FOR EACH ROW
             EXECUTE FUNCTION core.set_updated_at()',
            target_table
        );

    END LOOP;

END;
$$;


-- 9. REGISTER AUDIT TRIGGERS

DO $$
DECLARE
    target_table REGCLASS;
BEGIN

    FOREACH target_table IN ARRAY ARRAY[
        'reference.exchanges'::REGCLASS,
        'reference.data_sources'::REGCLASS,
        'core.companies'::REGCLASS,
        'core.company_identifiers'::REGCLASS,
        'core.company_aliases'::REGCLASS,
        'core.offerings'::REGCLASS,
        'core.securities'::REGCLASS,
        'core.offering_securities'::REGCLASS,
        'core.listings'::REGCLASS,
        'core.offering_events'::REGCLASS
    ]
    LOOP

        EXECUTE format(
            'CREATE TRIGGER trg_audit_row_change
             AFTER INSERT OR UPDATE OR DELETE ON %s
             FOR EACH ROW
             EXECUTE FUNCTION audit.log_row_change()',
            target_table
        );

    END LOOP;

END;
$$;


-- 10. AUDIT SECURITY

REVOKE ALL ON SCHEMA audit
FROM PUBLIC, ipo_core_app;

REVOKE ALL ON ALL TABLES IN SCHEMA audit
FROM PUBLIC, ipo_core_app;

REVOKE ALL ON SCHEMA migration
FROM PUBLIC, ipo_core_app;

