
BEGIN;

DO $$
DECLARE
    test_company_id UUID;
    previous_updated_at TIMESTAMPTZ;
    latest_updated_at TIMESTAMPTZ;
    audit_count INTEGER;
BEGIN

    INSERT INTO core.companies (
        legal_name,
        display_name
    )
    VALUES (
        'IPOFrame Audit Test',
        'Audit Test'
    )
    RETURNING id, updated_at
    INTO test_company_id, previous_updated_at;

    PERFORM pg_sleep(0.1);

    UPDATE core.companies
    SET industry = 'Technology'
    WHERE id = test_company_id
    RETURNING updated_at
    INTO latest_updated_at;

    IF latest_updated_at <= previous_updated_at THEN
        RAISE EXCEPTION 'Automatic timestamp update failed';
    END IF;

    RAISE NOTICE 'PASS: Automatic timestamp update';

    SELECT COUNT(*)
    INTO audit_count
    FROM audit.change_logs
    WHERE record_id = test_company_id
      AND table_name = 'companies'
      AND operation IN ('INSERT', 'UPDATE');

    IF audit_count <> 2 THEN
        RAISE EXCEPTION 'Expected two audit records';
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM audit.change_logs
        WHERE record_id = test_company_id
          AND operation = 'UPDATE'
          AND new_data ->> 'industry' = 'Technology'
    ) THEN
        RAISE EXCEPTION 'Audit snapshot incorrect';
    END IF;

    RAISE NOTICE 'PASS: Automatic audit logging';

END;
$$;

ROLLBACK;

