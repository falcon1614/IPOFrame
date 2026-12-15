
DO $$
BEGIN

    IF (SELECT COUNT(*) FROM reference.countries) < 23 THEN
        RAISE EXCEPTION 'Country seed data incomplete';
    END IF;

    IF (SELECT COUNT(*) FROM reference.currencies) < 22 THEN
        RAISE EXCEPTION 'Currency seed data incomplete';
    END IF;

    IF (SELECT COUNT(*) FROM reference.exchanges) < 27 THEN
        RAISE EXCEPTION 'Exchange seed data incomplete';
    END IF;

    IF (SELECT COUNT(*) FROM reference.data_sources) < 32 THEN
        RAISE EXCEPTION 'Data source registry incomplete';
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM reference.exchanges
        WHERE mic = 'XNSE'
          AND country_code = 'IN'
          AND default_currency_code = 'INR'
          AND timezone = 'Asia/Kolkata'
    ) THEN
        RAISE EXCEPTION 'NSE reference data incorrect';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM reference.exchanges e
        WHERE NOT EXISTS (
            SELECT 1
            FROM pg_timezone_names t
            WHERE t.name = e.timezone
        )
    ) THEN
        RAISE EXCEPTION 'Invalid exchange timezone';
    END IF;

    RAISE NOTICE 'PASS: Reference data tests';

END;
$$;

