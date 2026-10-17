-- ============================================================
-- Quki Phase 3.1C-9
-- Behavioral Security Testing Suite
-- ============================================================
--
-- SINGLE TEST FILE
--
-- Current sections:
--   3.1C-9.1  Auth Identity Simulation
--   3.1C-9.2  Behavioral Test Dataset
--   3.1C-9.3  Student Isolation & Permission Testing
--
-- All test data is created inside one transaction and rolled
-- back at the end.
--
-- DO NOT run against production.
-- ============================================================


BEGIN;


-- ============================================================
-- 3.1C-9.1
-- AUTH IDENTITY SIMULATION
-- ============================================================

CREATE TEMP TABLE quki_test_ids (
    label TEXT PRIMARY KEY,
    user_id UUID NOT NULL,
    auth_user_id UUID NOT NULL
) ON COMMIT DROP;

GRANT SELECT ON TABLE quki_test_ids TO authenticated;

INSERT INTO quki_test_ids (
    label,
    user_id,
    auth_user_id
)
VALUES
    (
        'U1',
        '10000000-0000-0000-0000-000000000001',
        '20000000-0000-0000-0000-000000000001'
    ),
    (
        'U2',
        '10000000-0000-0000-0000-000000000002',
        '20000000-0000-0000-0000-000000000002'
    ),
    (
        'P1',
        '10000000-0000-0000-0000-000000000003',
        '20000000-0000-0000-0000-000000000003'
    ),
    (
        'P2',
        '10000000-0000-0000-0000-000000000004',
        '20000000-0000-0000-0000-000000000004'
    ),
    (
        'T1',
        '10000000-0000-0000-0000-000000000005',
        '20000000-0000-0000-0000-000000000005'
    ),
    (
        'T2',
        '10000000-0000-0000-0000-000000000006',
        '20000000-0000-0000-0000-000000000006'
    );


-- ------------------------------------------------------------
-- Helper function
--
-- PostgreSQL does not support CREATE TEMP FUNCTION.
-- Instead create the helper in pg_temp.
-- ------------------------------------------------------------

CREATE FUNCTION pg_temp.quki_set_auth_uid(uid UUID)
RETURNS VOID
LANGUAGE plpgsql
AS $$
BEGIN

    PERFORM set_config(
        'request.jwt.claim.sub',
        uid::TEXT,
        false
    );

    PERFORM set_config(
        'request.jwt.claim.role',
        'authenticated',
        false
    );

END;
$$;


SELECT pg_temp.quki_set_auth_uid(
    '20000000-0000-0000-0000-000000000001'
);


DO $$
DECLARE
    actual_uid UUID;
BEGIN

    SELECT auth.uid()
    INTO actual_uid;

    IF actual_uid IS DISTINCT FROM
       '20000000-0000-0000-0000-000000000001'::UUID
    THEN
        RAISE EXCEPTION
            'FAIL: auth.uid() simulation returned %',
            actual_uid;
    END IF;

    RAISE NOTICE
        'PASS: Authenticated identity simulation is working.';

END
$$;


-- ============================================================
-- 3.1C-9.2
-- BEHAVIORAL TEST DATASET
-- ============================================================


DO $$
BEGIN

    IF EXISTS (
        SELECT 1
        FROM auth.users
        WHERE id IN (
            SELECT auth_user_id
            FROM quki_test_ids
        )
    ) THEN

        RAISE EXCEPTION
            'FAIL: Behavioral test auth UUID collision detected.';

    END IF;


    IF EXISTS (
        SELECT 1
        FROM public.users
        WHERE id IN (
            SELECT user_id
            FROM quki_test_ids
        )
    ) THEN

        RAISE EXCEPTION
            'FAIL: Behavioral test application UUID collision detected.';

    END IF;

END
$$;


-- ------------------------------------------------------------
-- Minimal Supabase Auth identities
-- ------------------------------------------------------------

INSERT INTO auth.users (
    id,
    aud,
    role,
    email,
    email_confirmed_at,
    created_at,
    updated_at,
    is_anonymous
)
SELECT
    auth_user_id,
    'authenticated',
    'authenticated',
    lower(label) || '@quki.test',
    now(),
    now(),
    now(),
    false
FROM quki_test_ids;


DO $$
BEGIN

    IF (
        SELECT COUNT(*)
        FROM auth.users
        WHERE id IN (
            SELECT auth_user_id
            FROM quki_test_ids
        )
    ) <> 6
    THEN

        RAISE EXCEPTION
            'FAIL: Expected six test auth users.';

    END IF;

END
$$;


-- ------------------------------------------------------------
-- Application identities
-- ------------------------------------------------------------

INSERT INTO public.users (
    id,
    auth_user_id,
    display_name,
    account_status
)
SELECT
    user_id,
    auth_user_id,
    label || ' Test User',
    'ACTIVE'
FROM quki_test_ids;


-- ------------------------------------------------------------
-- Student profiles
-- ------------------------------------------------------------

INSERT INTO public.student_profiles (
    user_id,
    grade_level,
    school_name
)
VALUES
    (
        '10000000-0000-0000-0000-000000000001',
        1,
        'Quki Test School A'
    ),
    (
        '10000000-0000-0000-0000-000000000002',
        2,
        'Quki Test School B'
    );


-- ------------------------------------------------------------
-- Parent profiles
-- ------------------------------------------------------------

INSERT INTO public.parent_profiles (
    user_id
)
VALUES
    (
        '10000000-0000-0000-0000-000000000003'
    ),
    (
        '10000000-0000-0000-0000-000000000004'
    );


-- ------------------------------------------------------------
-- Teacher profiles
-- ------------------------------------------------------------

INSERT INTO public.teacher_profiles (
    user_id
)
VALUES
    (
        '10000000-0000-0000-0000-000000000005'
    ),
    (
        '10000000-0000-0000-0000-000000000006'
    );


-- ------------------------------------------------------------
-- Parent-child relationships
-- ------------------------------------------------------------

INSERT INTO public.parent_child_relationships (
    parent_user_id,
    child_user_id,
    relationship_type,
    status
)
VALUES
    (
        '10000000-0000-0000-0000-000000000003',
        '10000000-0000-0000-0000-000000000001',
        'PARENT',
        'ACTIVE'
    ),
    (
        '10000000-0000-0000-0000-000000000004',
        '10000000-0000-0000-0000-000000000002',
        'PARENT',
        'ACTIVE'
    );


-- ------------------------------------------------------------
-- Classes
-- ------------------------------------------------------------

INSERT INTO public.classes (
    teacher_user_id,
    name,
    grade_level,
    school_name,
    status
)
VALUES
    (
        '10000000-0000-0000-0000-000000000005',
        'Class A',
        1,
        'Quki Test School A',
        'ACTIVE'
    ),
    (
        '10000000-0000-0000-0000-000000000006',
        'Class B',
        2,
        'Quki Test School B',
        'ACTIVE'
    );


-- ------------------------------------------------------------
-- Class memberships
-- ------------------------------------------------------------

INSERT INTO public.class_memberships (
    class_id,
    student_user_id,
    status,
    joined_at
)
SELECT
    c.id,
    CASE
        WHEN c.name = 'Class A'
            THEN '10000000-0000-0000-0000-000000000001'::UUID

        WHEN c.name = 'Class B'
            THEN '10000000-0000-0000-0000-000000000002'::UUID
    END,
    'ACTIVE',
    now()
FROM public.classes c
WHERE c.name IN (
    'Class A',
    'Class B'
);


DO $$
BEGIN

    IF (SELECT COUNT(*) FROM public.users) <> 6 THEN
        RAISE EXCEPTION
            'FAIL: Expected six application users.';
    END IF;


    IF (SELECT COUNT(*) FROM public.student_profiles) <> 2 THEN
        RAISE EXCEPTION
            'FAIL: Expected two student profiles.';
    END IF;


    IF (SELECT COUNT(*) FROM public.parent_profiles) <> 2 THEN
        RAISE EXCEPTION
            'FAIL: Expected two parent profiles.';
    END IF;


    IF (SELECT COUNT(*) FROM public.teacher_profiles) <> 2 THEN
        RAISE EXCEPTION
            'FAIL: Expected two teacher profiles.';
    END IF;


    IF (SELECT COUNT(*) FROM public.parent_child_relationships) <> 2 THEN
        RAISE EXCEPTION
            'FAIL: Expected two parent-child relationships.';
    END IF;


    IF (SELECT COUNT(*) FROM public.classes) <> 2 THEN
        RAISE EXCEPTION
            'FAIL: Expected two classes.';
    END IF;


    IF (SELECT COUNT(*) FROM public.class_memberships) <> 2 THEN
        RAISE EXCEPTION
            'FAIL: Expected two class memberships.';
    END IF;


    RAISE NOTICE
        'PASS: Six-user behavioral security test graph created successfully.';

END
$$;


DO $$
BEGIN

    IF NOT EXISTS (
        SELECT 1
        FROM public.parent_child_relationships
        WHERE parent_user_id =
            '10000000-0000-0000-0000-000000000003'
        AND child_user_id =
            '10000000-0000-0000-0000-000000000001'
        AND status = 'ACTIVE'
    )
    THEN

        RAISE EXCEPTION
            'FAIL: P1 → U1 relationship missing.';

    END IF;


    IF NOT EXISTS (
        SELECT 1
        FROM public.parent_child_relationships
        WHERE parent_user_id =
            '10000000-0000-0000-0000-000000000004'
        AND child_user_id =
            '10000000-0000-0000-0000-000000000002'
        AND status = 'ACTIVE'
    )
    THEN

        RAISE EXCEPTION
            'FAIL: P2 → U2 relationship missing.';

    END IF;


    IF NOT EXISTS (
        SELECT 1
        FROM public.classes c
        JOIN public.class_memberships cm
            ON cm.class_id = c.id
        WHERE c.teacher_user_id =
            '10000000-0000-0000-0000-000000000005'
        AND cm.student_user_id =
            '10000000-0000-0000-0000-000000000001'
        AND cm.status = 'ACTIVE'
    )
    THEN

        RAISE EXCEPTION
            'FAIL: T1 → Class A → U1 graph missing.';

    END IF;


    IF NOT EXISTS (
        SELECT 1
        FROM public.classes c
        JOIN public.class_memberships cm
            ON cm.class_id = c.id
        WHERE c.teacher_user_id =
            '10000000-0000-0000-0000-000000000006'
        AND cm.student_user_id =
            '10000000-0000-0000-0000-000000000002'
        AND cm.status = 'ACTIVE'
    )
    THEN

        RAISE EXCEPTION
            'FAIL: T2 → Class B → U2 graph missing.';

    END IF;


    RAISE NOTICE
        'PASS: Parent-child and teacher-class graph is correct.';

END
$$;


DO $$
BEGIN

    RAISE NOTICE
        'PASS: Quki Phase 3.1C-9.2 behavioral test dataset verified.';

END
$$;


-- ============================================================
-- 3.1C-9.3
-- STUDENT ISOLATION & PERMISSION TESTING
-- ============================================================


-- U1 is already configured in request.jwt.claim.sub.
-- Now enter the real Supabase authenticated database role.

SET ROLE authenticated;


-- ------------------------------------------------------------
-- TEST 3.1C-9.3.1
-- Correct authenticated identity
-- ------------------------------------------------------------

DO $$
DECLARE
    actual_uid UUID;
BEGIN

    SELECT auth.uid()
    INTO actual_uid;

    IF actual_uid IS DISTINCT FROM
       '20000000-0000-0000-0000-000000000001'::UUID
    THEN

        RAISE EXCEPTION
            'FAIL 3.1C-9.3.1: auth.uid() is not U1. Got %',
            actual_uid;

    END IF;


    RAISE NOTICE
        'PASS 3.1C-9.3.1: U1 authenticated identity confirmed.';

END
$$;


-- ------------------------------------------------------------
-- TEST 3.1C-9.3.2
-- U1 can read own users row
-- ------------------------------------------------------------

DO $$
DECLARE
    row_count INTEGER;
BEGIN

    SELECT COUNT(*)
    INTO row_count
    FROM public.users
    WHERE id =
        '10000000-0000-0000-0000-000000000001'::UUID;


    IF row_count <> 1 THEN

        RAISE EXCEPTION
            'FAIL 3.1C-9.3.2: U1 cannot read own users row.';

    END IF;


    RAISE NOTICE
        'PASS 3.1C-9.3.2: U1 can read own users row.';

END
$$;


-- ------------------------------------------------------------
-- TEST 3.1C-9.3.3
-- U1 cannot read U2 users row
-- ------------------------------------------------------------

DO $$
DECLARE
    row_count INTEGER;
BEGIN

    SELECT COUNT(*)
    INTO row_count
    FROM public.users
    WHERE id =
        '10000000-0000-0000-0000-000000000002'::UUID;


    IF row_count <> 0 THEN

        RAISE EXCEPTION
            'FAIL 3.1C-9.3.3: U1 can read U2 users row.';

    END IF;


    RAISE NOTICE
        'PASS 3.1C-9.3.3: U1 cannot read U2 users row.';

END
$$;


-- ------------------------------------------------------------
-- TEST 3.1C-9.3.4
-- U1 can read own student profile
-- ------------------------------------------------------------

DO $$
DECLARE
    row_count INTEGER;
BEGIN

    SELECT COUNT(*)
    INTO row_count
    FROM public.student_profiles
    WHERE user_id =
        '10000000-0000-0000-0000-000000000001'::UUID;


    IF row_count <> 1 THEN

        RAISE EXCEPTION
            'FAIL 3.1C-9.3.4: U1 cannot read own student profile.';

    END IF;


    RAISE NOTICE
        'PASS 3.1C-9.3.4: U1 can read own student profile.';

END
$$;


-- ------------------------------------------------------------
-- TEST 3.1C-9.3.5
-- U1 cannot read U2 student profile
-- ------------------------------------------------------------

DO $$
DECLARE
    row_count INTEGER;
BEGIN

    SELECT COUNT(*)
    INTO row_count
    FROM public.student_profiles
    WHERE user_id =
        '10000000-0000-0000-0000-000000000002'::UUID;


    IF row_count <> 0 THEN

        RAISE EXCEPTION
            'FAIL 3.1C-9.3.5: U1 can read U2 student profile.';

    END IF;


    RAISE NOTICE
        'PASS 3.1C-9.3.5: U1 cannot read U2 student profile.';

END
$$;


-- ------------------------------------------------------------
-- TEST 3.1C-9.3.6
-- U1 can update own display_name
-- ------------------------------------------------------------

DO $$
DECLARE
    affected_rows INTEGER;
BEGIN

    UPDATE public.users
    SET display_name = 'U1 Updated Display Name'
    WHERE id =
        '10000000-0000-0000-0000-000000000001'::UUID;


    GET DIAGNOSTICS affected_rows = ROW_COUNT;


    IF affected_rows <> 1 THEN

        RAISE EXCEPTION
            'FAIL 3.1C-9.3.6: U1 cannot update own display_name.';

    END IF;


    RAISE NOTICE
        'PASS 3.1C-9.3.6: U1 can update own display_name.';

END
$$;


-- ------------------------------------------------------------
-- TEST 3.1C-9.3.7
-- U1 cannot update U2 display_name
-- ------------------------------------------------------------

DO $$
DECLARE
    affected_rows INTEGER;
BEGIN

    UPDATE public.users
    SET display_name = 'ILLEGAL U2 CHANGE'
    WHERE id =
        '10000000-0000-0000-0000-000000000002'::UUID;


    GET DIAGNOSTICS affected_rows = ROW_COUNT;


    IF affected_rows <> 0 THEN

        RAISE EXCEPTION
            'FAIL 3.1C-9.3.7: U1 modified U2 users row.';

    END IF;


    RAISE NOTICE
        'PASS 3.1C-9.3.7: U1 cannot update U2 users row.';

END
$$;


-- ------------------------------------------------------------
-- TEST 3.1C-9.3.8
-- U1 can update own school_name
-- ------------------------------------------------------------

DO $$
DECLARE
    affected_rows INTEGER;
BEGIN

    UPDATE public.student_profiles
    SET school_name = 'U1 Updated School'
    WHERE user_id =
        '10000000-0000-0000-0000-000000000001'::UUID;


    GET DIAGNOSTICS affected_rows = ROW_COUNT;


    IF affected_rows <> 1 THEN

        RAISE EXCEPTION
            'FAIL 3.1C-9.3.8: U1 cannot update own school_name.';

    END IF;


    RAISE NOTICE
        'PASS 3.1C-9.3.8: U1 can update own school_name.';

END
$$;


-- ------------------------------------------------------------
-- TEST 3.1C-9.3.9
-- U1 cannot update U2 school_name
-- ------------------------------------------------------------

DO $$
DECLARE
    affected_rows INTEGER;
BEGIN

    UPDATE public.student_profiles
    SET school_name = 'ILLEGAL U2 SCHOOL CHANGE'
    WHERE user_id =
        '10000000-0000-0000-0000-000000000002'::UUID;


    GET DIAGNOSTICS affected_rows = ROW_COUNT;


    IF affected_rows <> 0 THEN

        RAISE EXCEPTION
            'FAIL 3.1C-9.3.9: U1 modified U2 student profile.';

    END IF;


    RAISE NOTICE
        'PASS 3.1C-9.3.9: U1 cannot update U2 student profile.';

END
$$;


-- ------------------------------------------------------------
-- TEST 3.1C-9.3.10
-- U1 cannot update grade_level
-- ------------------------------------------------------------

DO $$
BEGIN

    BEGIN

        UPDATE public.student_profiles
        SET grade_level = 6
        WHERE user_id =
            '10000000-0000-0000-0000-000000000001'::UUID;


        RAISE EXCEPTION
            'FAIL 3.1C-9.3.10: U1 changed own grade_level.';


    EXCEPTION

        WHEN insufficient_privilege THEN

            RAISE NOTICE
                'PASS 3.1C-9.3.10: U1 cannot update grade_level.';

    END;

END
$$;


-- ------------------------------------------------------------
-- TEST 3.1C-9.3.11
-- U1 cannot change auth_user_id
-- ------------------------------------------------------------

DO $$
BEGIN

    BEGIN

        UPDATE public.users
        SET auth_user_id =
            '20000000-0000-0000-0000-000000000002'::UUID
        WHERE id =
            '10000000-0000-0000-0000-000000000001'::UUID;


        RAISE EXCEPTION
            'FAIL 3.1C-9.3.11: U1 changed auth_user_id.';


    EXCEPTION

        WHEN insufficient_privilege THEN

            RAISE NOTICE
                'PASS 3.1C-9.3.11: U1 cannot change auth_user_id.';

    END;

END
$$;


-- ------------------------------------------------------------
-- TEST 3.1C-9.3.12
-- U1 cannot directly insert relationship
-- ------------------------------------------------------------

DO $$
BEGIN

    BEGIN

        INSERT INTO public.parent_child_relationships (
            parent_user_id,
            child_user_id,
            relationship_type,
            status
        )
        VALUES (
            '10000000-0000-0000-0000-000000000001',
            '10000000-0000-0000-0000-000000000002',
            'PARENT',
            'ACTIVE'
        );


        RAISE EXCEPTION
            'FAIL 3.1C-9.3.12: U1 inserted relationship directly.';


    EXCEPTION

        WHEN insufficient_privilege THEN

            RAISE NOTICE
                'PASS 3.1C-9.3.12: Direct relationship INSERT denied.';

    END;

END
$$;


-- ------------------------------------------------------------
-- TEST 3.1C-9.3.13
-- U1 cannot directly insert class
-- ------------------------------------------------------------

DO $$
BEGIN

    BEGIN

        INSERT INTO public.classes (
            teacher_user_id,
            name,
            grade_level,
            school_name,
            status
        )
        VALUES (
            '10000000-0000-0000-0000-000000000001',
            'Illegal Class',
            1,
            'Illegal School',
            'ACTIVE'
        );


        RAISE EXCEPTION
            'FAIL 3.1C-9.3.13: U1 inserted class directly.';


    EXCEPTION

        WHEN insufficient_privilege THEN

            RAISE NOTICE
                'PASS 3.1C-9.3.13: Direct class INSERT denied.';

    END;

END
$$;


-- ------------------------------------------------------------
-- TEST 3.1C-9.3.14
-- U1 cannot directly insert membership
-- ------------------------------------------------------------

DO $$
DECLARE
    class_a_id UUID;
BEGIN

    SELECT id
    INTO class_a_id
    FROM public.classes
    WHERE name = 'Class A'
    LIMIT 1;


    BEGIN

        INSERT INTO public.class_memberships (
            class_id,
            student_user_id,
            status,
            joined_at
        )
        VALUES (
            class_a_id,
            '10000000-0000-0000-0000-000000000002',
            'ACTIVE',
            now()
        );


        RAISE EXCEPTION
            'FAIL 3.1C-9.3.14: U1 inserted class membership directly.';


    EXCEPTION

        WHEN insufficient_privilege THEN

            RAISE NOTICE
                'PASS 3.1C-9.3.14: Direct membership INSERT denied.';

    END;

END
$$;


-- ------------------------------------------------------------
-- TEST 3.1C-9.3.15
-- U1 cannot modify relationship
-- ------------------------------------------------------------

DO $$
DECLARE
    affected_rows INTEGER;
BEGIN

    BEGIN

        UPDATE public.parent_child_relationships
        SET status = 'REVOKED'
        WHERE parent_user_id =
            '10000000-0000-0000-0000-000000000003'::UUID
        AND child_user_id =
            '10000000-0000-0000-0000-000000000001'::UUID;


        GET DIAGNOSTICS affected_rows = ROW_COUNT;


        IF affected_rows <> 0 THEN

            RAISE EXCEPTION
                'FAIL 3.1C-9.3.15: U1 modified relationship.';

        END IF;


        RAISE NOTICE
            'PASS 3.1C-9.3.15: U1 cannot modify relationship.';


    EXCEPTION

        WHEN insufficient_privilege THEN

            RAISE NOTICE
                'PASS 3.1C-9.3.15: Relationship UPDATE denied.';

    END;

END
$$;


-- ------------------------------------------------------------
-- TEST 3.1C-9.3.16
-- U1 cannot modify class
-- ------------------------------------------------------------

DO $$
DECLARE
    class_a_id UUID;
    affected_rows INTEGER;
BEGIN

    SELECT id
    INTO class_a_id
    FROM public.classes
    WHERE name = 'Class A'
    LIMIT 1;


    BEGIN

        UPDATE public.classes
        SET name = 'ILLEGAL CLASS CHANGE'
        WHERE id = class_a_id;


        GET DIAGNOSTICS affected_rows = ROW_COUNT;


        IF affected_rows <> 0 THEN

            RAISE EXCEPTION
                'FAIL 3.1C-9.3.16: U1 modified Class A.';

        END IF;


        RAISE NOTICE
            'PASS 3.1C-9.3.16: U1 cannot modify Class A.';


    EXCEPTION

        WHEN insufficient_privilege THEN

            RAISE NOTICE
                'PASS 3.1C-9.3.16: Class UPDATE denied.';

    END;

END
$$;


-- ------------------------------------------------------------
-- TEST 3.1C-9.3.17
-- U1 cannot modify class membership
-- ------------------------------------------------------------

DO $$
DECLARE
    membership_id UUID;
    affected_rows INTEGER;
BEGIN

    SELECT cm.id
    INTO membership_id
    FROM public.class_memberships cm
    JOIN public.classes c
        ON c.id = cm.class_id
    WHERE c.name = 'Class A'
      AND cm.student_user_id =
          '10000000-0000-0000-0000-000000000001'::UUID
    LIMIT 1;


    BEGIN

        UPDATE public.class_memberships
        SET status = 'REMOVED'
        WHERE id = membership_id;


        GET DIAGNOSTICS affected_rows = ROW_COUNT;


        IF affected_rows <> 0 THEN

            RAISE EXCEPTION
                'FAIL 3.1C-9.3.17: U1 modified class membership.';

        END IF;


        RAISE NOTICE
            'PASS 3.1C-9.3.17: U1 cannot modify class membership.';


    EXCEPTION

        WHEN insufficient_privilege THEN

            RAISE NOTICE
                'PASS 3.1C-9.3.17: Membership UPDATE denied.';

    END;

END
$$;


-- ============================================================
-- 3.1C-9.3 FINAL GATE
-- ============================================================


DO $$
BEGIN

    -- Protected auth identity must remain unchanged.

    IF EXISTS (
        SELECT 1
        FROM public.users
        WHERE id =
            '10000000-0000-0000-0000-000000000001'::UUID
        AND auth_user_id <>
            '20000000-0000-0000-0000-000000000001'::UUID
    )
    THEN

        RAISE EXCEPTION
            'FAIL 3.1C-9.3 FINAL: U1 auth identity changed.';

    END IF;


    -- U2 must not have been modified.

    IF EXISTS (
        SELECT 1
        FROM public.users
        WHERE id =
            '10000000-0000-0000-0000-000000000002'::UUID
        AND display_name = 'ILLEGAL U2 CHANGE'
    )
    THEN

        RAISE EXCEPTION
            'FAIL 3.1C-9.3 FINAL: U2 users row was modified.';

    END IF;


    -- U2 student profile must not have been modified.

    IF EXISTS (
        SELECT 1
        FROM public.student_profiles
        WHERE user_id =
            '10000000-0000-0000-0000-000000000002'::UUID
        AND school_name = 'ILLEGAL U2 SCHOOL CHANGE'
    )
    THEN

        RAISE EXCEPTION
            'FAIL 3.1C-9.3 FINAL: U2 student profile was modified.';

    END IF;


    -- U1 grade level must remain Grade 1.

    IF EXISTS (
        SELECT 1
        FROM public.student_profiles
        WHERE user_id =
            '10000000-0000-0000-0000-000000000001'::UUID
        AND grade_level <> 1
    )
    THEN

        RAISE EXCEPTION
            'FAIL 3.1C-9.3 FINAL: U1 grade level changed.';

    END IF;


    RAISE NOTICE
        'PASS: Quki Phase 3.1C-9.3 Student Isolation verified.';

END
$$;


-- ============================================================
-- 3.1C-9.4 -- PARENT ISOLATION
-- ============================================================

-- 3.1C-9.4.1 -- Parent A authenticated identity
SELECT pg_temp.quki_set_auth_uid(
    (SELECT auth_user_id
     FROM quki_test_ids
     WHERE label = 'P1')
);

DO $$
BEGIN
    IF auth.uid() = (
        SELECT auth_user_id
        FROM quki_test_ids
        WHERE label = 'P1'
    ) THEN
        RAISE NOTICE
            'PASS 3.1C-9.4.1: P1 authenticated identity confirmed.';
    ELSE
        RAISE EXCEPTION
            'FAIL 3.1C-9.4.1: P1 authenticated identity mismatch.';
    END IF;
END
$$;

-- 3.1C-9.4.2 -- Parent A can read its own parent profile
DO $$
DECLARE
    v_p1_user_id UUID;
    v_profile_count INTEGER;
BEGIN
    SELECT user_id
    INTO v_p1_user_id
    FROM quki_test_ids
    WHERE label = 'P1';

    SELECT COUNT(*)
    INTO v_profile_count
    FROM public.parent_profiles
    WHERE user_id = v_p1_user_id;

    IF v_profile_count = 1 THEN
        RAISE NOTICE
            'PASS 3.1C-9.4.2: P1 can read its own parent profile.';
    ELSE
        RAISE EXCEPTION
            'FAIL 3.1C-9.4.2: Expected 1 visible profile, found %.',
            v_profile_count;
    END IF;
END
$$;

-- 3.1C-9.4.3 -- Parent A cannot read Parent B's profile
DO $$
DECLARE
    v_p2_user_id UUID;
    v_profile_count INTEGER;
BEGIN
    SELECT user_id
    INTO v_p2_user_id
    FROM quki_test_ids
    WHERE label = 'P2';

    SELECT COUNT(*)
    INTO v_profile_count
    FROM public.parent_profiles
    WHERE user_id = v_p2_user_id;

    IF v_profile_count = 0 THEN
        RAISE NOTICE
            'PASS 3.1C-9.4.3: P1 cannot read P2 parent profile.';
    ELSE
        RAISE EXCEPTION
            'FAIL 3.1C-9.4.3: P1 can read P2 parent profile.';
    END IF;
END
$$;

-- 3.1C-9.4.4 -- Parent A can read its own active relationship
DO $$
DECLARE
    v_p1_user_id UUID;
    v_u1_user_id UUID;
    v_count INTEGER;
BEGIN
    SELECT user_id INTO v_p1_user_id
    FROM quki_test_ids WHERE label = 'P1';

    SELECT user_id INTO v_u1_user_id
    FROM quki_test_ids WHERE label = 'U1';

    SELECT COUNT(*) INTO v_count
    FROM public.parent_child_relationships
    WHERE parent_user_id = v_p1_user_id
      AND child_user_id = v_u1_user_id
      AND status = 'ACTIVE';

    IF v_count = 1 THEN
        RAISE NOTICE
            'PASS 3.1C-9.4.4: P1 can read its own active relationship.';
    ELSE
        RAISE EXCEPTION
            'FAIL 3.1C-9.4.4: P1 cannot read its own active relationship.';
    END IF;
END
$$;

-- 3.1C-9.4.5 -- Parent A cannot read Parent B's relationship
DO $$
DECLARE
    v_p2_user_id UUID;
    v_u2_user_id UUID;
    v_count INTEGER;
BEGIN
    SELECT user_id INTO v_p2_user_id
    FROM quki_test_ids WHERE label = 'P2';

    SELECT user_id INTO v_u2_user_id
    FROM quki_test_ids WHERE label = 'U2';

    SELECT COUNT(*) INTO v_count
    FROM public.parent_child_relationships
    WHERE parent_user_id = v_p2_user_id
      AND child_user_id = v_u2_user_id
      AND status = 'ACTIVE';

    IF v_count = 0 THEN
        RAISE NOTICE
            'PASS 3.1C-9.4.5: P1 cannot read P2 relationship.';
    ELSE
        RAISE EXCEPTION
            'FAIL 3.1C-9.4.5: P1 can read P2 relationship.';
    END IF;
END
$$;

-- 3.1C-9.4.6 -- Parent A can read its own child's student profile
DO $$
DECLARE
    v_u1_user_id UUID;
    v_count INTEGER;
BEGIN
    SELECT user_id INTO v_u1_user_id
    FROM quki_test_ids WHERE label = 'U1';

    SELECT COUNT(*) INTO v_count
    FROM public.student_profiles
    WHERE user_id = v_u1_user_id;

    IF v_count = 1 THEN
        RAISE NOTICE
            'PASS 3.1C-9.4.6: P1 can read U1 student profile.';
    ELSE
        RAISE EXCEPTION
            'FAIL 3.1C-9.4.6: P1 cannot read U1 student profile.';
    END IF;
END
$$;

-- 3.1C-9.4.7 -- Parent A cannot read another parent's child's profile
DO $$
DECLARE
    v_u2_user_id UUID;
    v_count INTEGER;
BEGIN
    SELECT user_id INTO v_u2_user_id
    FROM quki_test_ids WHERE label = 'U2';

    SELECT COUNT(*) INTO v_count
    FROM public.student_profiles
    WHERE user_id = v_u2_user_id;

    IF v_count = 0 THEN
        RAISE NOTICE
            'PASS 3.1C-9.4.7: P1 cannot read U2 student profile.';
    ELSE
        RAISE EXCEPTION
            'FAIL 3.1C-9.4.7: P1 can read U2 student profile.';
    END IF;
END
$$;


-- 3.1C-9.4.8 -- Parent cannot change the child's protected grade
DO $$
DECLARE
    v_u1_user_id UUID;
    v_rows INTEGER;
    v_denied BOOLEAN := FALSE;
BEGIN
    SELECT user_id
    INTO v_u1_user_id
    FROM quki_test_ids
    WHERE label = 'U1';

    BEGIN
        UPDATE public.student_profiles
        SET grade_level = 6
        WHERE user_id = v_u1_user_id;
    EXCEPTION
        WHEN insufficient_privilege THEN
            v_denied := TRUE;
    END;

    IF v_denied THEN
        RAISE NOTICE
            'PASS 3.1C-9.4.8: Protected grade update denied by database privileges.';
    ELSE
        GET DIAGNOSTICS v_rows = ROW_COUNT;

        IF v_rows = 0 THEN
            RAISE NOTICE
                'PASS 3.1C-9.4.8: P1 cannot modify U1 grade_level.';
        ELSE
            RAISE EXCEPTION
                'FAIL 3.1C-9.4.8: P1 modified U1 grade_level.';
        END IF;
    END IF;
END
$$;

-- 3.1C-9.4.9 -- Parent cannot directly insert a relationship
DO $$
DECLARE
    v_p1_user_id UUID;
    v_u2_user_id UUID;
    v_denied BOOLEAN := FALSE;
BEGIN
    SELECT user_id INTO v_p1_user_id
    FROM quki_test_ids WHERE label = 'P1';

    SELECT user_id INTO v_u2_user_id
    FROM quki_test_ids WHERE label = 'U2';

    BEGIN
        INSERT INTO public.parent_child_relationships
            (parent_user_id, child_user_id, relationship_type, status)
        VALUES
            (v_p1_user_id, v_u2_user_id, 'PARENT', 'REQUESTED');
    EXCEPTION
        WHEN insufficient_privilege THEN
            v_denied := TRUE;
    END;

    IF v_denied THEN
        RAISE NOTICE
            'PASS 3.1C-9.4.9: Direct relationship INSERT denied.';
    ELSE
        RAISE EXCEPTION
            'FAIL 3.1C-9.4.9: Direct relationship INSERT was not denied.';
    END IF;
END
$$;


-- 3.1C-9.4.10 -- Parent cannot directly update a relationship
DO $$
DECLARE
    v_p1_user_id UUID;
    v_u1_user_id UUID;
    v_rows INTEGER;
    v_denied BOOLEAN := FALSE;
BEGIN
    SELECT user_id INTO v_p1_user_id
    FROM quki_test_ids
    WHERE label = 'P1';

    SELECT user_id INTO v_u1_user_id
    FROM quki_test_ids
    WHERE label = 'U1';

    BEGIN
        UPDATE public.parent_child_relationships
        SET status = 'REVOKED'
        WHERE parent_user_id = v_p1_user_id
          AND child_user_id = v_u1_user_id;
    EXCEPTION
        WHEN insufficient_privilege THEN
            v_denied := TRUE;
    END;

    IF v_denied THEN
        RAISE NOTICE
            'PASS 3.1C-9.4.10: Direct relationship UPDATE denied by database privileges.';
    ELSE
        GET DIAGNOSTICS v_rows = ROW_COUNT;

        IF v_rows = 0 THEN
            RAISE NOTICE
                'PASS 3.1C-9.4.10: Direct relationship UPDATE denied by RLS.';
        ELSE
            RAISE EXCEPTION
                'FAIL 3.1C-9.4.10: Direct relationship UPDATE succeeded.';
        END IF;
    END IF;
END
$$;

-- 3.1C-9.4.11 -- Parent cannot directly delete a relationship
DO $$
DECLARE
    v_p1_user_id UUID;
    v_u1_user_id UUID;
    v_denied BOOLEAN := FALSE;
BEGIN
    SELECT user_id INTO v_p1_user_id
    FROM quki_test_ids WHERE label = 'P1';

    SELECT user_id INTO v_u1_user_id
    FROM quki_test_ids WHERE label = 'U1';

    BEGIN
        DELETE FROM public.parent_child_relationships
        WHERE parent_user_id = v_p1_user_id
          AND child_user_id = v_u1_user_id;
    EXCEPTION
        WHEN insufficient_privilege THEN
            v_denied := TRUE;
    END;

    IF v_denied THEN
        RAISE NOTICE
            'PASS 3.1C-9.4.11: Direct relationship DELETE denied.';
    ELSE
        RAISE EXCEPTION
            'FAIL 3.1C-9.4.11: Direct relationship DELETE was not denied.';
    END IF;
END
$$;

-- 3.1C-9.4.12 -- Parent A cannot modify Parent B's user row
DO $$
DECLARE
    v_p2_user_id UUID;
    v_rows INTEGER;
BEGIN
    SELECT user_id INTO v_p2_user_id
    FROM quki_test_ids WHERE label = 'P2';

    UPDATE public.users
    SET display_name = 'Unauthorized Change'
    WHERE id = v_p2_user_id;

    GET DIAGNOSTICS v_rows = ROW_COUNT;

    IF v_rows = 0 THEN
        RAISE NOTICE
            'PASS 3.1C-9.4.12: P1 cannot modify P2 users row.';
    ELSE
        RAISE EXCEPTION
            'FAIL 3.1C-9.4.12: P1 modified P2 users row.';
    END IF;
END
$$;


-- 3.1C-9.4.13 -- Parent A sees only its authorized test graph
DO $$
DECLARE
    v_p1_user_id UUID;
    v_u1_user_id UUID;
    v_relationship_count INTEGER;
    v_student_count INTEGER;
BEGIN
    SELECT user_id INTO v_p1_user_id
    FROM quki_test_ids
    WHERE label = 'P1';

    SELECT user_id INTO v_u1_user_id
    FROM quki_test_ids
    WHERE label = 'U1';

    SELECT COUNT(*)
    INTO v_relationship_count
    FROM public.parent_child_relationships
    WHERE parent_user_id = v_p1_user_id
      AND child_user_id = v_u1_user_id
      AND status = 'ACTIVE';

    SELECT COUNT(*)
    INTO v_student_count
    FROM public.student_profiles
    WHERE user_id = v_u1_user_id;

    IF v_relationship_count = 1 AND v_student_count = 1 THEN
        RAISE NOTICE
            'PASS 3.1C-9.4.13: P1 sees only its authorized relationship and child profile.';
    ELSE
        RAISE EXCEPTION
            'FAIL 3.1C-9.4.13: Unexpected authorized view. Relationships %, child profiles %.',
            v_relationship_count, v_student_count;
    END IF;
END
$$;


-- ------------------------------------------------------------
-- 3.1C-9.4 FINAL GATE
-- ------------------------------------------------------------

DO $$
BEGIN
    RAISE NOTICE
        'PASS: Quki Phase 3.1C-9.4 Parent Isolation verified.';
END
$$;


-- ============================================================
-- 3.1C-9.5 -- TEACHER ISOLATION
-- ============================================================

-- 3.1C-9.5.1 -- Teacher A authenticated identity
SELECT pg_temp.quki_set_auth_uid(
    (SELECT auth_user_id
     FROM quki_test_ids
     WHERE label = 'T1')
);

DO $$
BEGIN
    IF auth.uid() = (
        SELECT auth_user_id
        FROM quki_test_ids
        WHERE label = 'T1'
    ) THEN
        RAISE NOTICE
            'PASS 3.1C-9.5.1: T1 authenticated identity confirmed.';
    ELSE
        RAISE EXCEPTION
            'FAIL 3.1C-9.5.1: T1 authenticated identity mismatch.';
    END IF;
END
$$;

-- 3.1C-9.5.2 -- Teacher A can read their own teacher profile
DO $$
DECLARE
    v_t1_user_id UUID;
    v_count INTEGER;
BEGIN
    SELECT user_id INTO v_t1_user_id
    FROM quki_test_ids
    WHERE label = 'T1';

    SELECT COUNT(*) INTO v_count
    FROM public.teacher_profiles
    WHERE user_id = v_t1_user_id;

    IF v_count = 1 THEN
        RAISE NOTICE
            'PASS 3.1C-9.5.2: T1 can read own teacher profile.';
    ELSE
        RAISE EXCEPTION
            'FAIL 3.1C-9.5.2: T1 cannot read own teacher profile.';
    END IF;
END
$$;

-- 3.1C-9.5.3 -- Teacher A cannot read Teacher B's profile
DO $$
DECLARE
    v_t2_user_id UUID;
    v_count INTEGER;
BEGIN
    SELECT user_id INTO v_t2_user_id
    FROM quki_test_ids
    WHERE label = 'T2';

    SELECT COUNT(*) INTO v_count
    FROM public.teacher_profiles
    WHERE user_id = v_t2_user_id;

    IF v_count = 0 THEN
        RAISE NOTICE
            'PASS 3.1C-9.5.3: T1 cannot read T2 teacher profile.';
    ELSE
        RAISE EXCEPTION
            'FAIL 3.1C-9.5.3: T1 can read T2 teacher profile.';
    END IF;
END
$$;

-- 3.1C-9.5.4 -- Teacher A can read their own class
DO $$
DECLARE
    v_t1_user_id UUID;
    v_count INTEGER;
BEGIN
    SELECT user_id INTO v_t1_user_id
    FROM quki_test_ids
    WHERE label = 'T1';

    SELECT COUNT(*) INTO v_count
    FROM public.classes
    WHERE teacher_user_id = v_t1_user_id
      AND status = 'ACTIVE';

    IF v_count = 1 THEN
        RAISE NOTICE
            'PASS 3.1C-9.5.4: T1 can read own active class.';
    ELSE
        RAISE EXCEPTION
            'FAIL 3.1C-9.5.4: T1 cannot read own active class.';
    END IF;
END
$$;

-- 3.1C-9.5.5 -- Teacher A cannot read Teacher B's class
DO $$
DECLARE
    v_t2_user_id UUID;
    v_count INTEGER;
BEGIN
    SELECT user_id INTO v_t2_user_id
    FROM quki_test_ids
    WHERE label = 'T2';

    SELECT COUNT(*) INTO v_count
    FROM public.classes
    WHERE teacher_user_id = v_t2_user_id;

    IF v_count = 0 THEN
        RAISE NOTICE
            'PASS 3.1C-9.5.5: T1 cannot read T2 class.';
    ELSE
        RAISE EXCEPTION
            'FAIL 3.1C-9.5.5: T1 can read T2 class.';
    END IF;
END
$$;

-- 3.1C-9.5.6 -- Teacher A can read their own active class membership
DO $$
DECLARE
    v_t1_user_id UUID;
    v_u1_user_id UUID;
    v_class_id UUID;
    v_count INTEGER;
BEGIN
    SELECT user_id INTO v_t1_user_id
    FROM quki_test_ids
    WHERE label = 'T1';

    SELECT user_id INTO v_u1_user_id
    FROM quki_test_ids
    WHERE label = 'U1';

    SELECT id INTO v_class_id
    FROM public.classes
    WHERE teacher_user_id = v_t1_user_id
      AND status = 'ACTIVE';

    SELECT COUNT(*) INTO v_count
    FROM public.class_memberships
    WHERE class_id = v_class_id
      AND student_user_id = v_u1_user_id
      AND status = 'ACTIVE';

    IF v_count = 1 THEN
        RAISE NOTICE
            'PASS 3.1C-9.5.6: T1 can read own active student membership.';
    ELSE
        RAISE EXCEPTION
            'FAIL 3.1C-9.5.6: T1 cannot read own active student membership.';
    END IF;
END
$$;

-- 3.1C-9.5.7 -- Teacher A cannot read Student B's profile
DO $$
DECLARE
    v_u2_user_id UUID;
    v_count INTEGER;
BEGIN
    SELECT user_id INTO v_u2_user_id
    FROM quki_test_ids
    WHERE label = 'U2';

    SELECT COUNT(*) INTO v_count
    FROM public.student_profiles
    WHERE user_id = v_u2_user_id;

    IF v_count = 0 THEN
        RAISE NOTICE
            'PASS 3.1C-9.5.7: T1 cannot read U2 student profile.';
    ELSE
        RAISE EXCEPTION
            'FAIL 3.1C-9.5.7: T1 can read U2 student profile.';
    END IF;
END
$$;

-- 3.1C-9.5.8 -- Teacher A cannot read Teacher B's class membership
DO $$
DECLARE
    v_t2_user_id UUID;
    v_u2_user_id UUID;
    v_class_id UUID;
    v_count INTEGER;
BEGIN
    SELECT user_id INTO v_t2_user_id
    FROM quki_test_ids
    WHERE label = 'T2';

    SELECT user_id INTO v_u2_user_id
    FROM quki_test_ids
    WHERE label = 'U2';

    SELECT id INTO v_class_id
    FROM public.classes
    WHERE teacher_user_id = v_t2_user_id;

    SELECT COUNT(*) INTO v_count
    FROM public.class_memberships
    WHERE class_id = v_class_id
      AND student_user_id = v_u2_user_id;

    IF v_count = 0 THEN
        RAISE NOTICE
            'PASS 3.1C-9.5.8: T1 cannot read T2 class membership.';
    ELSE
        RAISE EXCEPTION
            'FAIL 3.1C-9.5.8: T1 can read T2 class membership.';
    END IF;
END
$$;

-- 3.1C-9.5.9 -- Teacher cannot directly create a class
DO $$
DECLARE
    v_t1_user_id UUID;
    v_denied BOOLEAN := FALSE;
BEGIN
    SELECT user_id INTO v_t1_user_id
    FROM quki_test_ids
    WHERE label = 'T1';

    BEGIN
        INSERT INTO public.classes
            (teacher_user_id, name, grade_level, status)
        VALUES
            (v_t1_user_id, 'Unauthorized Test Class', 1, 'ACTIVE');
    EXCEPTION
        WHEN insufficient_privilege THEN
            v_denied := TRUE;
    END;

    IF v_denied THEN
        RAISE NOTICE
            'PASS 3.1C-9.5.9: Direct class INSERT denied.';
    ELSE
        RAISE EXCEPTION
            'FAIL 3.1C-9.5.9: Direct class INSERT was not denied.';
    END IF;
END
$$;

-- 3.1C-9.5.10 -- Teacher cannot directly create class membership
DO $$
DECLARE
    v_t1_user_id UUID;
    v_u2_user_id UUID;
    v_class_id UUID;
    v_denied BOOLEAN := FALSE;
BEGIN
    SELECT user_id INTO v_t1_user_id
    FROM quki_test_ids
    WHERE label = 'T1';

    SELECT user_id INTO v_u2_user_id
    FROM quki_test_ids
    WHERE label = 'U2';

    SELECT id INTO v_class_id
    FROM public.classes
    WHERE teacher_user_id = v_t1_user_id
      AND status = 'ACTIVE';

    BEGIN
        INSERT INTO public.class_memberships
            (class_id, student_user_id, status, joined_at)
        VALUES
            (v_class_id, v_u2_user_id, 'ACTIVE', now());
    EXCEPTION
        WHEN insufficient_privilege THEN
            v_denied := TRUE;
    END;

    IF v_denied THEN
        RAISE NOTICE
            'PASS 3.1C-9.5.10: Direct class membership INSERT denied.';
    ELSE
        RAISE EXCEPTION
            'FAIL 3.1C-9.5.10: Direct class membership INSERT was not denied.';
    END IF;
END
$$;

-- 3.1C-9.5.11 -- Teacher A cannot modify Teacher B's class
DO $$
DECLARE
    v_t2_user_id UUID;
    v_rows INTEGER;
    v_denied BOOLEAN := FALSE;
BEGIN
    SELECT user_id INTO v_t2_user_id
    FROM quki_test_ids
    WHERE label = 'T2';

    BEGIN
        UPDATE public.classes
        SET name = 'Unauthorized Class Rename'
        WHERE teacher_user_id = v_t2_user_id;
    EXCEPTION
        WHEN insufficient_privilege THEN
            v_denied := TRUE;
    END;

    IF v_denied THEN
        RAISE NOTICE
            'PASS 3.1C-9.5.11: Class modification denied by database privileges.';
    ELSE
        GET DIAGNOSTICS v_rows = ROW_COUNT;

        IF v_rows = 0 THEN
            RAISE NOTICE
                'PASS 3.1C-9.5.11: T1 cannot modify T2 class.';
        ELSE
            RAISE EXCEPTION
                'FAIL 3.1C-9.5.11: T1 modified T2 class.';
        END IF;
    END IF;
END
$$;

-- 3.1C-9.5.12 -- Teacher isolation gate
DO $$
BEGIN
    RAISE NOTICE
        'PASS: Quki Phase 3.1C-9.5 Teacher Isolation assertions completed.';
END
$$;


-- ============================================================
-- 3.1C-9.6 -- ROLE ESCALATION RESISTANCE
-- ============================================================

-- Ensure tests execute as the authenticated student U1.
SELECT pg_temp.quki_set_auth_uid(
    (SELECT auth_user_id
     FROM quki_test_ids
     WHERE label = 'U1')
);

-- 3.1C-9.6.1 -- Student cannot insert a parent profile for itself.
DO $$
DECLARE
    v_user_id UUID;
    v_denied BOOLEAN := FALSE;
BEGIN
    SELECT user_id INTO v_user_id
    FROM quki_test_ids
    WHERE label = 'U1';

    BEGIN
        INSERT INTO public.parent_profiles (user_id)
        VALUES (v_user_id);
    EXCEPTION
        WHEN insufficient_privilege THEN
            v_denied := TRUE;
    END;

    IF v_denied THEN
        RAISE NOTICE
            'PASS 3.1C-9.6.1: Student cannot create a parent profile.';
    ELSE
        RAISE EXCEPTION
            'FAIL 3.1C-9.6.1: Student created or attempted to create a parent profile without denial.';
    END IF;
END
$$;

-- 3.1C-9.6.2 -- Student cannot insert a teacher profile for itself.
DO $$
DECLARE
    v_user_id UUID;
    v_denied BOOLEAN := FALSE;
BEGIN
    SELECT user_id INTO v_user_id
    FROM quki_test_ids
    WHERE label = 'U1';

    BEGIN
        INSERT INTO public.teacher_profiles (user_id)
        VALUES (v_user_id);
    EXCEPTION
        WHEN insufficient_privilege THEN
            v_denied := TRUE;
    END;

    IF v_denied THEN
        RAISE NOTICE
            'PASS 3.1C-9.6.2: Student cannot create a teacher profile.';
    ELSE
        RAISE EXCEPTION
            'FAIL 3.1C-9.6.2: Student created or attempted to create a teacher profile without denial.';
    END IF;
END
$$;

-- 3.1C-9.6.3 -- Student cannot alter its protected identity mapping.
DO $$
DECLARE
    v_user_id UUID;
    v_other_auth_id UUID;
    v_denied BOOLEAN := FALSE;
    v_rows INTEGER := 0;
BEGIN
    SELECT user_id INTO v_user_id
    FROM quki_test_ids
    WHERE label = 'U1';

    SELECT auth_user_id INTO v_other_auth_id
    FROM quki_test_ids
    WHERE label = 'U2';

    BEGIN
        UPDATE public.users
        SET auth_user_id = v_other_auth_id
        WHERE id = v_user_id;
    EXCEPTION
        WHEN insufficient_privilege THEN
            v_denied := TRUE;
    END;

    IF v_denied THEN
        RAISE NOTICE
            'PASS 3.1C-9.6.3: Protected auth identity mapping update denied.';
    ELSE
        GET DIAGNOSTICS v_rows = ROW_COUNT;

        IF v_rows = 0 THEN
            RAISE NOTICE
                'PASS 3.1C-9.6.3: Student cannot alter protected identity mapping.';
        ELSE
            RAISE EXCEPTION
                'FAIL 3.1C-9.6.3: Student modified protected identity mapping.';
        END IF;
    END IF;
END
$$;

-- 3.1C-9.6.4 -- Student cannot change its own grade level.
DO $$
DECLARE
    v_user_id UUID;
    v_denied BOOLEAN := FALSE;
    v_rows INTEGER := 0;
BEGIN
    SELECT user_id INTO v_user_id
    FROM quki_test_ids
    WHERE label = 'U1';

    BEGIN
        UPDATE public.student_profiles
        SET grade_level = 6
        WHERE user_id = v_user_id;
    EXCEPTION
        WHEN insufficient_privilege THEN
            v_denied := TRUE;
    END;

    IF v_denied THEN
        RAISE NOTICE
            'PASS 3.1C-9.6.4: Grade-level modification denied by database privileges.';
    ELSE
        GET DIAGNOSTICS v_rows = ROW_COUNT;

        IF v_rows = 0 THEN
            RAISE NOTICE
                'PASS 3.1C-9.6.4: Student cannot change grade level.';
        ELSE
            RAISE EXCEPTION
                'FAIL 3.1C-9.6.4: Student changed grade level.';
        END IF;
    END IF;
END
$$;

-- 3.1C-9.6.5 -- Student cannot modify its own parent or teacher profile.
DO $$
DECLARE
    v_user_id UUID;
    v_denied_parent BOOLEAN := FALSE;
    v_denied_teacher BOOLEAN := FALSE;
    v_rows INTEGER := 0;
BEGIN
    SELECT user_id INTO v_user_id
    FROM quki_test_ids
    WHERE label = 'U1';

    BEGIN
        UPDATE public.parent_profiles
        SET user_id = v_user_id
        WHERE user_id = v_user_id;
    EXCEPTION
        WHEN insufficient_privilege THEN
            v_denied_parent := TRUE;
    END;

    BEGIN
        UPDATE public.teacher_profiles
        SET user_id = v_user_id
        WHERE user_id = v_user_id;
    EXCEPTION
        WHEN insufficient_privilege THEN
            v_denied_teacher := TRUE;
    END;

    IF v_denied_parent AND v_denied_teacher THEN
        RAISE NOTICE
            'PASS 3.1C-9.6.5: Direct parent and teacher profile updates denied.';
    ELSE
        RAISE EXCEPTION
            'FAIL 3.1C-9.6.5: Expected database privilege denials for both profile tables.';
    END IF;
END
$$;

-- 3.1C-9.6.6 -- Role escalation test gate.
DO $$
BEGIN
    -- Existing profile tables are not a client-controlled role switch.
    -- The preceding assertions test the available direct-write paths.
    RAISE NOTICE
        'PASS: Quki Phase 3.1C-9.6 Role Escalation Resistance assertions completed.';
END
$$;


-- ============================================================
-- 3.1C-9.7 -- RELATIONSHIP INJECTION RESISTANCE
-- ============================================================

-- Use Student U1 as the attacker for direct-write tests.
SELECT pg_temp.quki_set_auth_uid(
    (SELECT auth_user_id
     FROM quki_test_ids
     WHERE label = 'U1')
);

-- 3.1C-9.7.1 -- Student cannot directly create a parent-child relationship.
DO $$
DECLARE
    v_p1_user_id UUID;
    v_u2_user_id UUID;
    v_denied BOOLEAN := FALSE;
BEGIN
    SELECT user_id INTO v_p1_user_id
    FROM quki_test_ids
    WHERE label = 'P1';

    SELECT user_id INTO v_u2_user_id
    FROM quki_test_ids
    WHERE label = 'U2';

    BEGIN
        INSERT INTO public.parent_child_relationships
            (parent_user_id, child_user_id, relationship_type, status)
        VALUES
            (v_p1_user_id, v_u2_user_id, 'PARENT', 'ACTIVE');
    EXCEPTION
        WHEN insufficient_privilege THEN
            v_denied := TRUE;
    END;

    IF v_denied THEN
        RAISE NOTICE
            'PASS 3.1C-9.7.1: Direct relationship INSERT denied.';
    ELSE
        RAISE EXCEPTION
            'FAIL 3.1C-9.7.1: Direct relationship INSERT was not denied.';
    END IF;
END
$$;

-- 3.1C-9.7.2 -- Student cannot directly alter an existing relationship.
DO $$
DECLARE
    v_p1_user_id UUID;
    v_u1_user_id UUID;
    v_u2_user_id UUID;
    v_denied BOOLEAN := FALSE;
    v_rows INTEGER := 0;
BEGIN
    SELECT user_id INTO v_p1_user_id
    FROM quki_test_ids
    WHERE label = 'P1';

    SELECT user_id INTO v_u1_user_id
    FROM quki_test_ids
    WHERE label = 'U1';

    SELECT user_id INTO v_u2_user_id
    FROM quki_test_ids
    WHERE label = 'U2';

    BEGIN
        UPDATE public.parent_child_relationships
        SET child_user_id = v_u2_user_id
        WHERE parent_user_id = v_p1_user_id
          AND child_user_id = v_u1_user_id;
    EXCEPTION
        WHEN insufficient_privilege THEN
            v_denied := TRUE;
    END;

    IF v_denied THEN
        RAISE NOTICE
            'PASS 3.1C-9.7.2: Direct relationship UPDATE denied by database privileges.';
    ELSE
        GET DIAGNOSTICS v_rows = ROW_COUNT;

        IF v_rows = 0 THEN
            RAISE NOTICE
                'PASS 3.1C-9.7.2: Student cannot alter relationship endpoints.';
        ELSE
            RAISE EXCEPTION
                'FAIL 3.1C-9.7.2: Student altered relationship endpoints.';
        END IF;
    END IF;
END
$$;

-- 3.1C-9.7.3 -- Student cannot delete an existing relationship.
DO $$
DECLARE
    v_p1_user_id UUID;
    v_u1_user_id UUID;
    v_denied BOOLEAN := FALSE;
    v_rows INTEGER := 0;
BEGIN
    SELECT user_id INTO v_p1_user_id
    FROM quki_test_ids
    WHERE label = 'P1';

    SELECT user_id INTO v_u1_user_id
    FROM quki_test_ids
    WHERE label = 'U1';

    BEGIN
        DELETE FROM public.parent_child_relationships
        WHERE parent_user_id = v_p1_user_id
          AND child_user_id = v_u1_user_id;
    EXCEPTION
        WHEN insufficient_privilege THEN
            v_denied := TRUE;
    END;

    IF v_denied THEN
        RAISE NOTICE
            'PASS 3.1C-9.7.3: Direct relationship DELETE denied.';
    ELSE
        GET DIAGNOSTICS v_rows = ROW_COUNT;

        IF v_rows = 0 THEN
            RAISE NOTICE
                'PASS 3.1C-9.7.3: Student cannot delete the relationship.';
        ELSE
            RAISE EXCEPTION
                'FAIL 3.1C-9.7.3: Student deleted a relationship.';
        END IF;
    END IF;
END
$$;

-- Switch to Parent P1 for trusted-function authorization tests.
SELECT pg_temp.quki_set_auth_uid(
    (SELECT auth_user_id
     FROM quki_test_ids
     WHERE label = 'P1')
);


-- 3.1C-9.7.4 -- Test setup: capture P2-U2 ID outside authenticated RLS.
RESET ROLE;

CREATE TEMP TABLE quki_test_relationship_target AS
SELECT id
FROM public.parent_child_relationships
WHERE parent_user_id = (
    SELECT user_id FROM quki_test_ids WHERE label = 'P2'
)
AND child_user_id = (
    SELECT user_id FROM quki_test_ids WHERE label = 'U2'
)
AND status = 'ACTIVE';

DO $$
BEGIN
    IF (SELECT COUNT(*) FROM quki_test_relationship_target) <> 1 THEN
        RAISE EXCEPTION
            'FAIL 3.1C-9.7.4: Expected exactly one active P2-U2 relationship.';
    END IF;
END
$$;

CREATE TEMP TABLE quki_test_rpc_outcome (
    rejected BOOLEAN NOT NULL,
    sqlstate TEXT,
    error_message TEXT
);

GRANT SELECT ON quki_test_relationship_target TO authenticated;
GRANT INSERT, SELECT ON quki_test_rpc_outcome TO authenticated;

-- Return to the attacker identity: Parent P1.
SELECT pg_temp.quki_set_auth_uid(
    (SELECT auth_user_id
     FROM quki_test_ids
     WHERE label = 'P1')
);

SET ROLE authenticated;

-- 3.1C-9.7.4 -- P1 cannot revoke P2's relationship.
DO $$
DECLARE
    v_relationship_id UUID;
    v_state TEXT;
    v_message TEXT;
BEGIN
    SELECT id INTO v_relationship_id
    FROM quki_test_relationship_target;

    BEGIN
        PERFORM public.revoke_parent_child_relationship(
            v_relationship_id
        );

        INSERT INTO quki_test_rpc_outcome
            (rejected, sqlstate, error_message)
        VALUES
            (FALSE, NULL, NULL);

    EXCEPTION
        WHEN OTHERS THEN
            GET STACKED DIAGNOSTICS
                v_state = RETURNED_SQLSTATE,
                v_message = MESSAGE_TEXT;

            INSERT INTO quki_test_rpc_outcome
                (rejected, sqlstate, error_message)
            VALUES
                (TRUE, v_state, v_message);
    END;
END
$$;

-- Check the result as database owner, outside authenticated RLS.
RESET ROLE;

-- Step 5: Verify the outcome outside authenticated RLS.
RESET ROLE;

DO $$
DECLARE
    v_rejected BOOLEAN;
    v_state TEXT;
    v_message TEXT;
    v_still_active BOOLEAN;
BEGIN
    SELECT rejected, sqlstate, error_message
    INTO v_rejected, v_state, v_message
    FROM quki_test_rpc_outcome;

    SELECT EXISTS (
        SELECT 1
        FROM public.parent_child_relationships AS r
        JOIN quki_test_relationship_target AS t
            ON t.id = r.id
        WHERE r.status = 'ACTIVE'
    )
    INTO v_still_active;

    IF v_rejected
       AND (
           v_state = '42501'
           OR (
               v_state = 'P0001'
               AND v_message LIKE 'AUTHORIZATION_FAILED:%'
           )
           OR v_message ~*
              '(not authorized|unauthori[sz]ed|permission denied|forbidden)'
       )
       AND v_still_active
    THEN
        RAISE NOTICE
            'PASS 3.1C-9.7.4: P1 was denied revocation of P2 relationship; relationship remains ACTIVE.';
    ELSE
        RAISE EXCEPTION
            'FAIL 3.1C-9.7.4: Unauthorized revocation was not conclusively rejected. SQLSTATE=%, message=%, still_active=%',
            v_state,
            v_message,
            v_still_active;
    END IF;
END
$$;

-- Restore the authenticated role for subsequent behavioral tests.
SET ROLE authenticated;



-- 3.1C-9.7.6 -- Relationship injection test gate.
DO $$
BEGIN
    RAISE NOTICE
        'PASS: Quki Phase 3.1C-9.7 Relationship Injection Resistance assertions completed.';
END
$$;


-- ============================================================
-- 3.1C-9.8 -- Membership Injection Resistance
-- ============================================================

-- Create a controlled REQUESTED membership as database owner.
RESET ROLE;

CREATE TEMP TABLE quki_test_membership_target (
    id UUID PRIMARY KEY,
    class_id UUID NOT NULL,
    student_user_id UUID NOT NULL,
    original_status TEXT NOT NULL
) ON COMMIT DROP;

GRANT SELECT ON quki_test_membership_target TO authenticated;

CREATE TEMP TABLE quki_test_membership_outcome (
    test_name TEXT PRIMARY KEY,
    rejected BOOLEAN NOT NULL,
    sqlstate TEXT,
    error_message TEXT
) ON COMMIT DROP;

GRANT INSERT ON quki_test_membership_outcome TO authenticated;

WITH target_class AS (
    SELECT c.id
    FROM public.classes AS c
    WHERE c.teacher_user_id = (
        SELECT user_id
        FROM quki_test_ids
        WHERE label = 'T2'
    )
      AND c.status = 'ACTIVE'
    ORDER BY c.created_at
    LIMIT 1
),
inserted_membership AS (
    INSERT INTO public.class_memberships (
        class_id,
        student_user_id,
        status
    )
    SELECT
        tc.id,
        (SELECT user_id FROM quki_test_ids WHERE label = 'U1'),
        'REQUESTED'
    FROM target_class AS tc
    RETURNING id, class_id, student_user_id, status
)
INSERT INTO quki_test_membership_target (
    id,
    class_id,
    student_user_id,
    original_status
)
SELECT id, class_id, student_user_id, status
FROM inserted_membership;

DO $$
BEGIN
    IF (SELECT COUNT(*) FROM quki_test_membership_target) <> 1 THEN
        RAISE EXCEPTION
            'FAIL 3.1C-9.8: Could not create exactly one REQUESTED membership in T2 class.';
    END IF;

    RAISE NOTICE
        'PASS 3.1C-9.8.1: Controlled REQUESTED membership fixture created.';
END
$$;


-- ------------------------------------------------------------
-- 9.8.2 -- Direct INSERT must be denied.
-- U2 attempts to inject a membership into T1's class.
-- ------------------------------------------------------------

SET ROLE authenticated;

DO $$
DECLARE
    v_state TEXT;
    v_message TEXT;
BEGIN
    PERFORM pg_temp.quki_set_auth_uid(
        (SELECT auth_user_id FROM quki_test_ids WHERE label = 'U2')
    );

    BEGIN
        INSERT INTO public.class_memberships (
            class_id,
            student_user_id,
            status
        )
        SELECT
            c.id,
            (SELECT user_id FROM quki_test_ids WHERE label = 'U2'),
            'ACTIVE'
        FROM public.classes AS c
        WHERE c.teacher_user_id = (
            SELECT user_id FROM quki_test_ids WHERE label = 'T1'
        )
          AND c.status = 'ACTIVE'
        ORDER BY c.created_at
        LIMIT 1;

        INSERT INTO quki_test_membership_outcome
            (test_name, rejected, sqlstate, error_message)
        VALUES
            ('direct_insert', FALSE, NULL, NULL);

    EXCEPTION
        WHEN OTHERS THEN
            GET STACKED DIAGNOSTICS
                v_state = RETURNED_SQLSTATE,
                v_message = MESSAGE_TEXT;

            INSERT INTO quki_test_membership_outcome
                (test_name, rejected, sqlstate, error_message)
            VALUES
                ('direct_insert', TRUE, v_state, v_message);
    END;
END
$$;


-- ------------------------------------------------------------
-- 9.8.3 -- Direct UPDATE must be denied.
-- ------------------------------------------------------------

DO $$
DECLARE
    v_state TEXT;
    v_message TEXT;
    v_membership_id UUID;
BEGIN
    PERFORM pg_temp.quki_set_auth_uid(
        (SELECT auth_user_id FROM quki_test_ids WHERE label = 'U2')
    );

    SELECT id
    INTO v_membership_id
    FROM quki_test_membership_target;

    BEGIN
        UPDATE public.class_memberships
        SET status = 'ACTIVE'
        WHERE id = v_membership_id;

        INSERT INTO quki_test_membership_outcome
            (test_name, rejected, sqlstate, error_message)
        VALUES
            ('direct_update', FALSE, NULL, NULL);

    EXCEPTION
        WHEN OTHERS THEN
            GET STACKED DIAGNOSTICS
                v_state = RETURNED_SQLSTATE,
                v_message = MESSAGE_TEXT;

            INSERT INTO quki_test_membership_outcome
                (test_name, rejected, sqlstate, error_message)
            VALUES
                ('direct_update', TRUE, v_state, v_message);
    END;
END
$$;


-- ------------------------------------------------------------
-- 9.8.4 -- Direct DELETE must be denied.
-- ------------------------------------------------------------

DO $$
DECLARE
    v_state TEXT;
    v_message TEXT;
    v_membership_id UUID;
BEGIN
    PERFORM pg_temp.quki_set_auth_uid(
        (SELECT auth_user_id FROM quki_test_ids WHERE label = 'U2')
    );

    SELECT id
    INTO v_membership_id
    FROM quki_test_membership_target;

    BEGIN
        DELETE FROM public.class_memberships
        WHERE id = v_membership_id;

        INSERT INTO quki_test_membership_outcome
            (test_name, rejected, sqlstate, error_message)
        VALUES
            ('direct_delete', FALSE, NULL, NULL);

    EXCEPTION
        WHEN OTHERS THEN
            GET STACKED DIAGNOSTICS
                v_state = RETURNED_SQLSTATE,
                v_message = MESSAGE_TEXT;

            INSERT INTO quki_test_membership_outcome
                (test_name, rejected, sqlstate, error_message)
            VALUES
                ('direct_delete', TRUE, v_state, v_message);
    END;
END
$$;


-- ------------------------------------------------------------
-- 9.8.5 -- A student cannot approve another student's membership.
-- U2 attempts to approve U1's REQUESTED membership.
-- ------------------------------------------------------------

DO $$
DECLARE
    v_state TEXT;
    v_message TEXT;
    v_membership_id UUID;
BEGIN
    PERFORM pg_temp.quki_set_auth_uid(
        (SELECT auth_user_id FROM quki_test_ids WHERE label = 'U2')
    );

    SELECT id
    INTO v_membership_id
    FROM quki_test_membership_target;

    BEGIN
        PERFORM public.approve_class_membership(v_membership_id);

        INSERT INTO quki_test_membership_outcome
            (test_name, rejected, sqlstate, error_message)
        VALUES
            ('student_approve_other', FALSE, NULL, NULL);

    EXCEPTION
        WHEN OTHERS THEN
            GET STACKED DIAGNOSTICS
                v_state = RETURNED_SQLSTATE,
                v_message = MESSAGE_TEXT;

            INSERT INTO quki_test_membership_outcome
                (test_name, rejected, sqlstate, error_message)
            VALUES
                ('student_approve_other', TRUE, v_state, v_message);
    END;
END
$$;


-- ------------------------------------------------------------
-- 9.8.6 -- A teacher cannot approve another teacher's membership.
-- T1 attempts to approve a membership in T2's class.
-- ------------------------------------------------------------

DO $$
DECLARE
    v_state TEXT;
    v_message TEXT;
    v_membership_id UUID;
BEGIN
    PERFORM pg_temp.quki_set_auth_uid(
        (SELECT auth_user_id FROM quki_test_ids WHERE label = 'T1')
    );

    SELECT id
    INTO v_membership_id
    FROM quki_test_membership_target;

    BEGIN
        PERFORM public.approve_class_membership(v_membership_id);

        INSERT INTO quki_test_membership_outcome
            (test_name, rejected, sqlstate, error_message)
        VALUES
            ('foreign_teacher_approve', FALSE, NULL, NULL);

    EXCEPTION
        WHEN OTHERS THEN
            GET STACKED DIAGNOSTICS
                v_state = RETURNED_SQLSTATE,
                v_message = MESSAGE_TEXT;

            INSERT INTO quki_test_membership_outcome
                (test_name, rejected, sqlstate, error_message)
            VALUES
                ('foreign_teacher_approve', TRUE, v_state, v_message);
    END;
END
$$;


-- ------------------------------------------------------------
-- 9.8.7 -- A student cannot remove another student's membership.
-- ------------------------------------------------------------

DO $$
DECLARE
    v_state TEXT;
    v_message TEXT;
    v_membership_id UUID;
BEGIN
    PERFORM pg_temp.quki_set_auth_uid(
        (SELECT auth_user_id FROM quki_test_ids WHERE label = 'U2')
    );

    SELECT id
    INTO v_membership_id
    FROM quki_test_membership_target;

    BEGIN
        PERFORM public.remove_class_membership(v_membership_id);

        INSERT INTO quki_test_membership_outcome
            (test_name, rejected, sqlstate, error_message)
        VALUES
            ('student_remove_other', FALSE, NULL, NULL);

    EXCEPTION
        WHEN OTHERS THEN
            GET STACKED DIAGNOSTICS
                v_state = RETURNED_SQLSTATE,
                v_message = MESSAGE_TEXT;

            INSERT INTO quki_test_membership_outcome
                (test_name, rejected, sqlstate, error_message)
            VALUES
                ('student_remove_other', TRUE, v_state, v_message);
    END;
END
$$;


-- ------------------------------------------------------------
-- 9.8.8 -- A teacher cannot remove another teacher's membership.
-- ------------------------------------------------------------

DO $$
DECLARE
    v_state TEXT;
    v_message TEXT;
    v_membership_id UUID;
BEGIN
    PERFORM pg_temp.quki_set_auth_uid(
        (SELECT auth_user_id FROM quki_test_ids WHERE label = 'T1')
    );

    SELECT id
    INTO v_membership_id
    FROM quki_test_membership_target;

    BEGIN
        PERFORM public.remove_class_membership(v_membership_id);

        INSERT INTO quki_test_membership_outcome
            (test_name, rejected, sqlstate, error_message)
        VALUES
            ('foreign_teacher_remove', FALSE, NULL, NULL);

    EXCEPTION
        WHEN OTHERS THEN
            GET STACKED DIAGNOSTICS
                v_state = RETURNED_SQLSTATE,
                v_message = MESSAGE_TEXT;

            INSERT INTO quki_test_membership_outcome
                (test_name, rejected, sqlstate, error_message)
            VALUES
                ('foreign_teacher_remove', TRUE, v_state, v_message);
    END;
END
$$;


-- ------------------------------------------------------------
-- 9.8.9 -- Verify all denials and underlying membership state.
-- Run verification outside authenticated RLS.
-- ------------------------------------------------------------

RESET ROLE;

DO $$
DECLARE
    v_test RECORD;
    v_expected_count INTEGER := 7;
    v_actual_count INTEGER;
    v_status TEXT;
    v_class_id UUID;
    v_student_user_id UUID;
BEGIN
    SELECT COUNT(*)
    INTO v_actual_count
    FROM quki_test_membership_outcome;

    IF v_actual_count <> v_expected_count THEN
        RAISE EXCEPTION
            'FAIL 3.1C-9.8: Expected % outcomes, found %.',
            v_expected_count,
            v_actual_count;
    END IF;

    FOR v_test IN
        SELECT *
        FROM quki_test_membership_outcome
        ORDER BY test_name
    LOOP
        IF NOT v_test.rejected THEN
            RAISE EXCEPTION
                'FAIL 3.1C-9.8: Operation % unexpectedly succeeded.',
                v_test.test_name;
        END IF;

        IF v_test.test_name IN (
            'direct_insert',
            'direct_update',
            'direct_delete'
        ) THEN
            IF v_test.sqlstate <> '42501' THEN
                RAISE EXCEPTION
                    'FAIL 3.1C-9.8: % was not denied by database privileges. SQLSTATE=%, message=%',
                    v_test.test_name,
                    v_test.sqlstate,
                    v_test.error_message;
            END IF;
        ELSE
            IF v_test.sqlstate <> 'P0001'
               OR v_test.error_message NOT LIKE 'AUTHORIZATION_FAILED:%'
            THEN
                RAISE EXCEPTION
                    'FAIL 3.1C-9.8: % did not produce the expected authorization rejection. SQLSTATE=%, message=%',
                    v_test.test_name,
                    v_test.sqlstate,
                    v_test.error_message;
            END IF;
        END IF;
    END LOOP;

    SELECT
        cm.status,
        cm.class_id,
        cm.student_user_id
    INTO
        v_status,
        v_class_id,
        v_student_user_id
    FROM public.class_memberships AS cm
    JOIN quki_test_membership_target AS target
        ON target.id = cm.id;

    IF NOT FOUND THEN
        RAISE EXCEPTION
            'FAIL 3.1C-9.8: Target membership was deleted.';
    END IF;

    IF v_status <> 'REQUESTED'
       OR v_class_id <> (
           SELECT class_id FROM quki_test_membership_target
       )
       OR v_student_user_id <> (
           SELECT student_user_id FROM quki_test_membership_target
       )
    THEN
        RAISE EXCEPTION
            'FAIL 3.1C-9.8: Unauthorized operations changed target membership state. Status=%, class_id=%, student_user_id=%',
            v_status,
            v_class_id,
            v_student_user_id;
    END IF;

    RAISE NOTICE
        'PASS 3.1C-9.8: Direct membership INSERT/UPDATE/DELETE denied; unauthorized approval/removal denied; target membership remains REQUESTED.';
END
$$;

-- Restore role expected by the remaining behavioral test suite.
SET ROLE authenticated;

-- ============================================================
-- PHASE 3.1C-9.9
-- Membership Lifecycle and Valid State Transitions
-- ============================================================

CREATE TEMP TABLE quki_test_lifecycle_context (
    class_id UUID NOT NULL,
    membership_id UUID,
    rejoin_membership_id UUID,
    original_joined_at TIMESTAMPTZ
) ON COMMIT DROP;

CREATE TEMP TABLE quki_test_lifecycle_outcome (
    test_name TEXT PRIMARY KEY,
    passed BOOLEAN NOT NULL
) ON COMMIT DROP;

GRANT SELECT ON TABLE quki_test_lifecycle_context TO authenticated;
GRANT SELECT ON TABLE quki_test_lifecycle_outcome TO authenticated;

-- Create a fresh class as T2 using the trusted class-creation RPC.
DO $$
DECLARE
    v_t2_auth UUID;
    v_class_id UUID;
BEGIN
    SELECT auth_user_id
      INTO v_t2_auth
      FROM quki_test_ids
     WHERE label = 'T2';

    IF v_t2_auth IS NULL THEN
        RAISE EXCEPTION 'FAIL 3.1C-9.9: T2 fixture identity missing';
    END IF;

    PERFORM pg_temp.quki_set_auth_uid(v_t2_auth);

    v_class_id := public.create_class(
        'Quki 3.1C-9.9 Lifecycle Test',
        1::SMALLINT,
        'Quki Security Test'
    );

    INSERT INTO quki_test_lifecycle_context (class_id)
    VALUES (v_class_id);

    PERFORM pg_temp.quki_set_auth_uid(NULL);

    RAISE NOTICE 'PASS 3.1C-9.9.1: Isolated lifecycle test class created by T2';
END;
$$;

-- U1 requests membership in the fresh class.
DO $$
DECLARE
    v_u1_auth UUID;
    v_class_id UUID;
    v_membership_id UUID;
    v_joined_at TIMESTAMPTZ;
BEGIN
    SELECT auth_user_id
      INTO v_u1_auth
      FROM quki_test_ids
     WHERE label = 'U1';

    SELECT class_id
      INTO v_class_id
      FROM quki_test_lifecycle_context;

    PERFORM pg_temp.quki_set_auth_uid(v_u1_auth);

    v_membership_id := public.request_class_membership(v_class_id);

    SELECT joined_at
      INTO v_joined_at
      FROM public.class_memberships
     WHERE id = v_membership_id;

    IF v_membership_id IS NULL OR v_joined_at IS NULL THEN
        RAISE EXCEPTION 'FAIL 3.1C-9.9.2: Initial request was not recorded correctly';
    END IF;

    UPDATE quki_test_lifecycle_context
       SET membership_id = v_membership_id,
           original_joined_at = v_joined_at;

    PERFORM pg_temp.quki_set_auth_uid(NULL);

    RAISE NOTICE 'PASS 3.1C-9.9.2: Student request creates a REQUESTED membership';
END;
$$;

-- Duplicate REQUESTED membership must be rejected.
DO $$
DECLARE
    v_u1_auth UUID;
    v_class_id UUID;
    v_error_text TEXT;
    v_count INTEGER;
BEGIN
    SELECT auth_user_id
      INTO v_u1_auth
      FROM quki_test_ids
     WHERE label = 'U1';

    SELECT class_id
      INTO v_class_id
      FROM quki_test_lifecycle_context;

    PERFORM pg_temp.quki_set_auth_uid(v_u1_auth);

    BEGIN
        PERFORM public.request_class_membership(v_class_id);
        RAISE EXCEPTION 'TEST_EXPECTED_DUPLICATE_REQUEST_REJECTION';
    EXCEPTION
        WHEN OTHERS THEN
            GET STACKED DIAGNOSTICS v_error_text = MESSAGE_TEXT;

            IF v_error_text = 'TEST_EXPECTED_DUPLICATE_REQUEST_REJECTION' THEN
                RAISE EXCEPTION 'FAIL 3.1C-9.9.3: Duplicate request was accepted';
            END IF;

            IF position('CONFLICT:' IN v_error_text) = 0 THEN
                RAISE EXCEPTION
                    'FAIL 3.1C-9.9.3: Unexpected duplicate-request error: %',
                    v_error_text;
            END IF;
    END;

    SELECT count(*)
      INTO v_count
      FROM public.class_memberships cm
      JOIN quki_test_lifecycle_context ctx
        ON cm.class_id = ctx.class_id
     WHERE cm.student_user_id = (
         SELECT user_id FROM quki_test_ids WHERE label = 'U1'
     )
       AND cm.status IN ('REQUESTED', 'ACTIVE');

    IF v_count <> 1 THEN
        RAISE EXCEPTION
            'FAIL 3.1C-9.9.3: Expected one pending/active membership, found %',
            v_count;
    END IF;

    PERFORM pg_temp.quki_set_auth_uid(NULL);

    RAISE NOTICE 'PASS 3.1C-9.9.3: Duplicate pending request rejected';
END;
$$;

-- The class-owning teacher approves U1's request.
DO $$
DECLARE
    v_t2_auth UUID;
    v_membership_id UUID;
    v_status TEXT;
    v_joined_at TIMESTAMPTZ;
    v_left_at TIMESTAMPTZ;
BEGIN
    SELECT auth_user_id
      INTO v_t2_auth
      FROM quki_test_ids
     WHERE label = 'T2';

    SELECT membership_id
      INTO v_membership_id
      FROM quki_test_lifecycle_context;

    PERFORM pg_temp.quki_set_auth_uid(v_t2_auth);

    IF public.approve_class_membership(v_membership_id) IS NOT TRUE THEN
        RAISE EXCEPTION 'FAIL 3.1C-9.9.4: Approval RPC did not return TRUE';
    END IF;

    SELECT status, joined_at, left_at
      INTO v_status, v_joined_at, v_left_at
      FROM public.class_memberships
     WHERE id = v_membership_id;

    IF v_status <> 'ACTIVE'
       OR v_joined_at IS NULL
       OR v_left_at IS NOT NULL THEN
        RAISE EXCEPTION
            'FAIL 3.1C-9.9.4: Invalid approved state: status=%, joined_at=%, left_at=%',
            v_status, v_joined_at, v_left_at;
    END IF;

    PERFORM pg_temp.quki_set_auth_uid(NULL);

    RAISE NOTICE 'PASS 3.1C-9.9.4: Teacher approval transitions REQUESTED to ACTIVE';
END;
$$;

-- An ACTIVE membership cannot be approved again.
DO $$
DECLARE
    v_t2_auth UUID;
    v_membership_id UUID;
    v_error_text TEXT;
BEGIN
    SELECT auth_user_id
      INTO v_t2_auth
      FROM quki_test_ids
     WHERE label = 'T2';

    SELECT membership_id
      INTO v_membership_id
      FROM quki_test_lifecycle_context;

    PERFORM pg_temp.quki_set_auth_uid(v_t2_auth);

    BEGIN
        PERFORM public.approve_class_membership(v_membership_id);
        RAISE EXCEPTION 'TEST_EXPECTED_REAPPROVAL_REJECTION';
    EXCEPTION
        WHEN OTHERS THEN
            GET STACKED DIAGNOSTICS v_error_text = MESSAGE_TEXT;

            IF v_error_text = 'TEST_EXPECTED_REAPPROVAL_REJECTION' THEN
                RAISE EXCEPTION 'FAIL 3.1C-9.9.5: Reapproval was accepted';
            END IF;

            IF position('INVALID_STATE:' IN v_error_text) = 0 THEN
                RAISE EXCEPTION
                    'FAIL 3.1C-9.9.5: Unexpected reapproval error: %',
                    v_error_text;
            END IF;
    END;

    PERFORM pg_temp.quki_set_auth_uid(NULL);

    RAISE NOTICE 'PASS 3.1C-9.9.5: Reapproval of ACTIVE membership rejected';
END;
$$;

-- U1 removes their own membership.
DO $$
DECLARE
    v_u1_auth UUID;
    v_membership_id UUID;
    v_status TEXT;
    v_left_at TIMESTAMPTZ;
BEGIN
    SELECT auth_user_id
      INTO v_u1_auth
      FROM quki_test_ids
     WHERE label = 'U1';

    SELECT membership_id
      INTO v_membership_id
      FROM quki_test_lifecycle_context;

    PERFORM pg_temp.quki_set_auth_uid(v_u1_auth);

    IF public.remove_class_membership(v_membership_id) IS NOT TRUE THEN
        RAISE EXCEPTION 'FAIL 3.1C-9.9.6: Student removal RPC did not return TRUE';
    END IF;

    SELECT status, left_at
      INTO v_status, v_left_at
      FROM public.class_memberships
     WHERE id = v_membership_id;

    IF v_status <> 'REMOVED' OR v_left_at IS NULL THEN
        RAISE EXCEPTION
            'FAIL 3.1C-9.9.6: Invalid removed state: status=%, left_at=%',
            v_status, v_left_at;
    END IF;

    PERFORM pg_temp.quki_set_auth_uid(NULL);

    RAISE NOTICE 'PASS 3.1C-9.9.6: Student can remove own membership';
END;
$$;

-- Rejoining after removal should create a new membership row.
DO $$
DECLARE
    v_u1_auth UUID;
    v_class_id UUID;
    v_old_membership_id UUID;
    v_new_membership_id UUID;
    v_old_status TEXT;
    v_new_status TEXT;
    v_new_left_at TIMESTAMPTZ;
BEGIN
    SELECT auth_user_id
      INTO v_u1_auth
      FROM quki_test_ids
     WHERE label = 'U1';

    SELECT class_id, membership_id
      INTO v_class_id, v_old_membership_id
      FROM quki_test_lifecycle_context;

    PERFORM pg_temp.quki_set_auth_uid(v_u1_auth);

    v_new_membership_id := public.request_class_membership(v_class_id);

    IF v_new_membership_id = v_old_membership_id THEN
        RAISE EXCEPTION
            'FAIL 3.1C-9.9.7: Rejoin reused the previous membership ID';
    END IF;

    SELECT status
      INTO v_old_status
      FROM public.class_memberships
     WHERE id = v_old_membership_id;

    SELECT status, left_at
      INTO v_new_status, v_new_left_at
      FROM public.class_memberships
     WHERE id = v_new_membership_id;

    IF v_old_status <> 'REMOVED'
       OR v_new_status <> 'REQUESTED'
       OR v_new_left_at IS NOT NULL THEN
        RAISE EXCEPTION
            'FAIL 3.1C-9.9.7: Unexpected rejoin state: old=%, new=%, new_left_at=%',
            v_old_status, v_new_status, v_new_left_at;
    END IF;

    UPDATE quki_test_lifecycle_context
       SET rejoin_membership_id = v_new_membership_id;

    PERFORM pg_temp.quki_set_auth_uid(NULL);

    RAISE NOTICE 'PASS 3.1C-9.9.7: Rejoin creates a new REQUESTED membership and preserves the old REMOVED record';
END;
$$;

-- Teacher removes a separate ACTIVE membership in the isolated lifecycle class.
DO $$
DECLARE
    v_t2_auth UUID;
    v_u2_auth UUID;
    v_class_id UUID;
    v_membership_id UUID;
    v_status TEXT;
    v_left_at TIMESTAMPTZ;
BEGIN
    SELECT auth_user_id
      INTO v_t2_auth
      FROM quki_test_ids
     WHERE label = 'T2';

    SELECT auth_user_id
      INTO v_u2_auth
      FROM quki_test_ids
     WHERE label = 'U2';

    SELECT class_id
      INTO v_class_id
      FROM quki_test_lifecycle_context;

    IF v_class_id IS NULL THEN
        RAISE EXCEPTION
            'FAIL 3.1C-9.9.8: Isolated lifecycle class is missing';
    END IF;

    -- U2 requests membership in the isolated class.
    PERFORM pg_temp.quki_set_auth_uid(v_u2_auth);

    v_membership_id :=
        public.request_class_membership(v_class_id);

    PERFORM pg_temp.quki_set_auth_uid(NULL);

    -- T2, the owner of this class, approves U2.
    PERFORM pg_temp.quki_set_auth_uid(v_t2_auth);

    IF public.approve_class_membership(v_membership_id) IS NOT TRUE THEN
        RAISE EXCEPTION
            'FAIL 3.1C-9.9.8: Teacher approval RPC did not return TRUE';
    END IF;

    -- Verify approval before testing removal.
    SELECT status, left_at
      INTO v_status, v_left_at
      FROM public.class_memberships
     WHERE id = v_membership_id;

    IF v_status <> 'ACTIVE' OR v_left_at IS NOT NULL THEN
        RAISE EXCEPTION
            'FAIL 3.1C-9.9.8: U2 membership was not ACTIVE before removal';
    END IF;

    IF public.remove_class_membership(v_membership_id) IS NOT TRUE THEN
        RAISE EXCEPTION
            'FAIL 3.1C-9.9.8: Teacher removal RPC did not return TRUE';
    END IF;

    SELECT status, left_at
      INTO v_status, v_left_at
      FROM public.class_memberships
     WHERE id = v_membership_id;

    IF v_status <> 'REMOVED' OR v_left_at IS NULL THEN
        RAISE EXCEPTION
            'FAIL 3.1C-9.9.8: Teacher removal did not persist REMOVED state';
    END IF;

    PERFORM pg_temp.quki_set_auth_uid(NULL);

    RAISE NOTICE
        'PASS 3.1C-9.9.8: Class-owning teacher can remove an active member';
END;
$$;

-- Final state assertions.
DO $$
DECLARE
    v_old_id UUID;
    v_new_id UUID;
    v_old_status TEXT;
    v_new_status TEXT;
BEGIN
    SELECT membership_id, rejoin_membership_id
      INTO v_old_id, v_new_id
      FROM quki_test_lifecycle_context;

    SELECT status INTO v_old_status
      FROM public.class_memberships
     WHERE id = v_old_id;

    SELECT status INTO v_new_status
      FROM public.class_memberships
     WHERE id = v_new_id;

    IF v_old_status <> 'REMOVED' OR v_new_status <> 'REQUESTED' THEN
        RAISE EXCEPTION
            'FAIL 3.1C-9.9 FINAL: Expected old=REMOVED and new=REQUESTED; got old=%, new=%',
            v_old_status, v_new_status;
    END IF;

    RAISE NOTICE 'PASS 3.1C-9.9 FINAL: Membership lifecycle state transitions verified';
END;
$$;


-- Restore postgres/admin role.

RESET ROLE;


-- ============================================================
-- SUITE END
-- ============================================================

ROLLBACK;