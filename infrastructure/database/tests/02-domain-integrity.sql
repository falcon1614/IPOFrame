
BEGIN;

DO $$
DECLARE
    company_a UUID;
    company_b UUID;
    offering_a UUID;
    security_a UUID;
    security_b UUID;
    offering_security UUID;
    exchange_id_value UUID;
    listing_id_value UUID;
BEGIN

    INSERT INTO core.companies (
        legal_name, display_name, country_code
    )
    VALUES ('Test Company A', 'Test A', 'IN')
    RETURNING id INTO company_a;

    INSERT INTO core.companies (
        legal_name, display_name, country_code
    )
    VALUES ('Test Company B', 'Test B', 'IN')
    RETURNING id INTO company_b;

    INSERT INTO core.offerings (
        company_id, currency_code, status
    )
    VALUES (company_a, 'INR', 'UPCOMING')
    RETURNING id INTO offering_a;

    INSERT INTO core.securities (
        company_id, security_type
    )
    VALUES (company_a, 'COMMON_STOCK')
    RETURNING id INTO security_a;

    INSERT INTO core.securities (
        company_id, security_type
    )
    VALUES (company_b, 'COMMON_STOCK')
    RETURNING id INTO security_b;

    INSERT INTO core.offering_securities (
        offering_id,
        security_id,
        company_id,
        currency_code,
        price_min,
        price_max,
        primary_quantity,
        secondary_quantity,
        lot_size
    )
    VALUES (
        offering_a,
        security_a,
        company_a,
        'INR',
        240,
        250,
        10000000,
        5000000,
        60
    )
    RETURNING id INTO offering_security;

    SELECT id INTO STRICT exchange_id_value
    FROM reference.exchanges
    WHERE mic = 'XNSE';

    INSERT INTO core.listings (
        offering_security_id,
        offering_id,
        security_id,
        exchange_id,
        currency_code
    )
    VALUES (
        offering_security,
        offering_a,
        security_a,
        exchange_id_value,
        'INR'
    )
    RETURNING id INTO listing_id_value;

    INSERT INTO core.offering_events (
        offering_id,
        listing_id,
        event_type,
        event_date
    )
    VALUES (
        offering_a,
        listing_id_value,
        'LISTING',
        CURRENT_DATE + 10
    );

    RAISE NOTICE 'PASS: Valid IPO domain relationships';


    -- Negative test: invalid company relationship

    BEGIN

        INSERT INTO core.offering_securities (
            offering_id,
            security_id,
            company_id
        )
        VALUES (
            offering_a,
            security_b,
            company_a
        );

        RAISE EXCEPTION
            'FAIL: Invalid company relationship accepted';

    EXCEPTION
        WHEN foreign_key_violation THEN
            RAISE NOTICE
                'PASS: Invalid company relationship rejected';
    END;


    -- Negative test: invalid price range

    BEGIN

        UPDATE core.offering_securities
        SET price_min = 300,
            price_max = 250
        WHERE id = offering_security;

        RAISE EXCEPTION
            'FAIL: Invalid price range accepted';

    EXCEPTION
        WHEN check_violation THEN
            RAISE NOTICE
                'PASS: Invalid price range rejected';
    END;


    -- Negative test: invalid lot size

    BEGIN

        UPDATE core.offering_securities
        SET lot_size = 0
        WHERE id = offering_security;

        RAISE EXCEPTION
            'FAIL: Invalid lot size accepted';

    EXCEPTION
        WHEN check_violation THEN
            RAISE NOTICE
                'PASS: Invalid lot size rejected';
    END;


    -- Negative test: duplicate listing

    BEGIN

        INSERT INTO core.listings (
            offering_security_id,
            offering_id,
            security_id,
            exchange_id
        )
        VALUES (
            offering_security,
            offering_a,
            security_a,
            exchange_id_value
        );

        RAISE EXCEPTION
            'FAIL: Duplicate listing accepted';

    EXCEPTION
        WHEN unique_violation THEN
            RAISE NOTICE
                'PASS: Duplicate listing rejected';
    END;

END;
$$;

ROLLBACK;

