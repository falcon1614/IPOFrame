
BEGIN;

SET LOCAL ROLE ipo_core_app;

DO $$
BEGIN

    IF NOT has_table_privilege(
        current_user,
        'reference.countries',
        'SELECT'
    ) THEN
        RAISE EXCEPTION 'Reference read permission missing';
    END IF;

    IF has_table_privilege(
        current_user,
        'reference.countries',
        'INSERT'
    ) THEN
        RAISE EXCEPTION 'Unauthorized reference write permission';
    END IF;

    IF NOT has_table_privilege(
        current_user,
        'core.offerings',
        'INSERT'
    ) THEN
        RAISE EXCEPTION 'Offering insert permission missing';
    END IF;

    IF has_table_privilege(
        current_user,
        'core.offerings',
        'DELETE'
    ) THEN
        RAISE EXCEPTION 'Unauthorized delete permission';
    END IF;

    IF has_schema_privilege(
        current_user,
        'audit',
        'USAGE'
    ) THEN
        RAISE EXCEPTION 'Unauthorized audit access';
    END IF;

    IF has_schema_privilege(
        current_user,
        'migration',
        'USAGE'
    ) THEN
        RAISE EXCEPTION 'Unauthorized migration access';
    END IF;

    IF has_schema_privilege(
        current_user,
        'core',
        'CREATE'
    ) THEN
        RAISE EXCEPTION 'Unauthorized DDL permission';
    END IF;

    RAISE NOTICE 'PASS: Application role permissions';

END;
$$;

ROLLBACK;

