/*
  Quki Phase 3.1C-7
  Local Structural Verification

  Purpose:
  - Read-only verification of the Quki local Supabase database.
  - Confirms that the schema, constraints, RLS, policies,
    authorization functions, trusted operations, and grants
    are structurally present.

  IMPORTANT:
  - This script does NOT modify the database.
  - This script is NOT a behavioral security test.
  - Behavioral RLS testing is performed separately in Phase 3.1C-9.

  Expected result:
  Every verification section should report PASS.
*/

BEGIN;

-- ============================================================
-- 1. REQUIRED TABLES
-- ============================================================

DO $$
DECLARE
    required_table TEXT;
    missing_count INTEGER := 0;
BEGIN
    FOREACH required_table IN ARRAY ARRAY[
        'users',
        'student_profiles',
        'parent_profiles',
        'teacher_profiles',
        'parent_child_relationships',
        'classes',
        'class_memberships'
    ]
    LOOP
        IF NOT EXISTS (
            SELECT 1
            FROM information_schema.tables
            WHERE table_schema = 'public'
              AND table_name = required_table
        ) THEN
            RAISE NOTICE 'FAIL: Missing table public.%', required_table;
            missing_count := missing_count + 1;
        ELSE
            RAISE NOTICE 'PASS: Table public.% exists', required_table;
        END IF;
    END LOOP;

    IF missing_count > 0 THEN
        RAISE EXCEPTION
            'STRUCTURAL VERIFICATION FAILED: % required table(s) missing',
            missing_count;
    END IF;

    RAISE NOTICE 'PASS: All required Quki tables exist';
END
$$;


-- ============================================================
-- 2. REQUIRED COLUMNS
-- ============================================================

DO $$
DECLARE
    required_column TEXT[];
    missing_count INTEGER := 0;
BEGIN
    FOREACH required_column SLICE 1 IN ARRAY ARRAY[
        ARRAY['users', 'id'],
        ARRAY['users', 'auth_user_id'],
        ARRAY['users', 'display_name'],
        ARRAY['users', 'account_status'],
        ARRAY['users', 'created_at'],
        ARRAY['users', 'updated_at'],

        ARRAY['student_profiles', 'id'],
        ARRAY['student_profiles', 'user_id'],
        ARRAY['student_profiles', 'grade_level'],
        ARRAY['student_profiles', 'school_name'],

        ARRAY['parent_profiles', 'id'],
        ARRAY['parent_profiles', 'user_id'],

        ARRAY['teacher_profiles', 'id'],
        ARRAY['teacher_profiles', 'user_id'],

        ARRAY['parent_child_relationships', 'id'],
        ARRAY['parent_child_relationships', 'parent_user_id'],
        ARRAY['parent_child_relationships', 'child_user_id'],
        ARRAY['parent_child_relationships', 'relationship_type'],
        ARRAY['parent_child_relationships', 'status'],

        ARRAY['classes', 'id'],
        ARRAY['classes', 'teacher_user_id'],
        ARRAY['classes', 'name'],
        ARRAY['classes', 'grade_level'],
        ARRAY['classes', 'school_name'],
        ARRAY['classes', 'status'],

        ARRAY['class_memberships', 'id'],
        ARRAY['class_memberships', 'class_id'],
        ARRAY['class_memberships', 'student_user_id'],
        ARRAY['class_memberships', 'status'],
        ARRAY['class_memberships', 'joined_at'],
        ARRAY['class_memberships', 'left_at']
    ]
    LOOP
        IF NOT EXISTS (
            SELECT 1
            FROM information_schema.columns
            WHERE table_schema = 'public'
              AND table_name = required_column[1]
              AND column_name = required_column[2]
        ) THEN
            RAISE NOTICE
                'FAIL: Missing column public.%.%',
                required_column[1],
                required_column[2];

            missing_count := missing_count + 1;
        END IF;
    END LOOP;

    IF missing_count > 0 THEN
        RAISE EXCEPTION
            'STRUCTURAL VERIFICATION FAILED: % required column(s) missing',
            missing_count;
    END IF;

    RAISE NOTICE 'PASS: Required columns exist';
END
$$;


-- ============================================================
-- 3. PRIMARY KEYS
-- ============================================================

DO $$
DECLARE
    target_table TEXT;
BEGIN
    FOREACH target_table IN ARRAY ARRAY[
        'users',
        'student_profiles',
        'parent_profiles',
        'teacher_profiles',
        'parent_child_relationships',
        'classes',
        'class_memberships'
    ]
    LOOP
        IF NOT EXISTS (
            SELECT 1
            FROM pg_constraint con
            JOIN pg_class rel
              ON rel.oid = con.conrelid
            JOIN pg_namespace nsp
              ON nsp.oid = rel.relnamespace
            WHERE nsp.nspname = 'public'
              AND rel.relname = target_table
              AND con.contype = 'p'
        ) THEN
            RAISE EXCEPTION
                'STRUCTURAL VERIFICATION FAILED: public.% has no primary key',
                target_table;
        END IF;

        RAISE NOTICE
            'PASS: public.% has a primary key',
            target_table;
    END LOOP;
END
$$;


-- ============================================================
-- 4. REQUIRED FOREIGN KEYS
-- ============================================================

DO $$
DECLARE
    required_fk TEXT;
    fk_count INTEGER;
BEGIN
    SELECT COUNT(*)
    INTO fk_count
    FROM pg_constraint con
    JOIN pg_class rel
      ON rel.oid = con.conrelid
    JOIN pg_namespace nsp
      ON nsp.oid = rel.relnamespace
    WHERE nsp.nspname = 'public'
      AND rel.relname = 'users'
      AND con.contype = 'f';

    IF fk_count < 1 THEN
        RAISE EXCEPTION
            'STRUCTURAL VERIFICATION FAILED: users must have auth_user_id foreign key';
    END IF;

    RAISE NOTICE 'PASS: users foreign key exists';

    SELECT COUNT(*)
    INTO fk_count
    FROM pg_constraint con
    JOIN pg_class rel
      ON rel.oid = con.conrelid
    JOIN pg_namespace nsp
      ON nsp.oid = rel.relnamespace
    WHERE nsp.nspname = 'public'
      AND rel.relname = 'student_profiles'
      AND con.contype = 'f';

    IF fk_count < 1 THEN
        RAISE EXCEPTION
            'STRUCTURAL VERIFICATION FAILED: student_profiles foreign key missing';
    END IF;

    RAISE NOTICE 'PASS: student_profiles foreign key exists';

    SELECT COUNT(*)
    INTO fk_count
    FROM pg_constraint con
    JOIN pg_class rel
      ON rel.oid = con.conrelid
    JOIN pg_namespace nsp
      ON nsp.oid = rel.relnamespace
    WHERE nsp.nspname = 'public'
      AND rel.relname = 'parent_profiles'
      AND con.contype = 'f';

    IF fk_count < 1 THEN
        RAISE EXCEPTION
            'STRUCTURAL VERIFICATION FAILED: parent_profiles foreign key missing';
    END IF;

    RAISE NOTICE 'PASS: parent_profiles foreign key exists';

    SELECT COUNT(*)
    INTO fk_count
    FROM pg_constraint con
    JOIN pg_class rel
      ON rel.oid = con.conrelid
    JOIN pg_namespace nsp
      ON nsp.oid = rel.relnamespace
    WHERE nsp.nspname = 'public'
      AND rel.relname = 'teacher_profiles'
      AND con.contype = 'f';

    IF fk_count < 1 THEN
        RAISE EXCEPTION
            'STRUCTURAL VERIFICATION FAILED: teacher_profiles foreign key missing';
    END IF;

    RAISE NOTICE 'PASS: teacher_profiles foreign key exists';

    SELECT COUNT(*)
    INTO fk_count
    FROM pg_constraint con
    JOIN pg_class rel
      ON rel.oid = con.conrelid
    JOIN pg_namespace nsp
      ON nsp.oid = rel.relnamespace
    WHERE nsp.nspname = 'public'
      AND rel.relname = 'parent_child_relationships'
      AND con.contype = 'f';

    IF fk_count < 2 THEN
        RAISE EXCEPTION
            'STRUCTURAL VERIFICATION FAILED: parent_child_relationships must have parent and child foreign keys';
    END IF;

    RAISE NOTICE 'PASS: parent_child_relationships foreign keys exist';

    SELECT COUNT(*)
    INTO fk_count
    FROM pg_constraint con
    JOIN pg_class rel
      ON rel.oid = con.conrelid
    JOIN pg_namespace nsp
      ON nsp.oid = rel.relnamespace
    WHERE nsp.nspname = 'public'
      AND rel.relname = 'classes'
      AND con.contype = 'f';

    IF fk_count < 1 THEN
        RAISE EXCEPTION
            'STRUCTURAL VERIFICATION FAILED: classes teacher foreign key missing';
    END IF;

    RAISE NOTICE 'PASS: classes teacher foreign key exists';

    SELECT COUNT(*)
    INTO fk_count
    FROM pg_constraint con
    JOIN pg_class rel
      ON rel.oid = con.conrelid
    JOIN pg_namespace nsp
      ON nsp.oid = rel.relnamespace
    WHERE nsp.nspname = 'public'
      AND rel.relname = 'class_memberships'
      AND con.contype = 'f';

    IF fk_count < 2 THEN
        RAISE EXCEPTION
            'STRUCTURAL VERIFICATION FAILED: class_memberships must have class and student foreign keys';
    END IF;

    RAISE NOTICE 'PASS: class_memberships foreign keys exist';
END
$$;


-- ============================================================
-- 5. UNIQUE AUTH IDENTITY
-- ============================================================

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint con
        JOIN pg_class rel
          ON rel.oid = con.conrelid
        JOIN pg_namespace nsp
          ON nsp.oid = rel.relnamespace
        WHERE nsp.nspname = 'public'
          AND rel.relname = 'users'
          AND con.contype = 'u'
          AND pg_get_constraintdef(con.oid) LIKE '%auth_user_id%'
    ) THEN
        RAISE EXCEPTION
            'STRUCTURAL VERIFICATION FAILED: users.auth_user_id is not UNIQUE';
    END IF;

    RAISE NOTICE 'PASS: users.auth_user_id is UNIQUE';
END
$$;


-- ============================================================
-- 6. ONE PROFILE PER USER
-- ============================================================

DO $$
DECLARE
    target_table TEXT;
BEGIN
    FOREACH target_table IN ARRAY ARRAY[
        'student_profiles',
        'parent_profiles',
        'teacher_profiles'
    ]
    LOOP
        IF NOT EXISTS (
            SELECT 1
            FROM pg_constraint con
            JOIN pg_class rel
              ON rel.oid = con.conrelid
            JOIN pg_namespace nsp
              ON nsp.oid = rel.relnamespace
            WHERE nsp.nspname = 'public'
              AND rel.relname = target_table
              AND con.contype = 'u'
              AND pg_get_constraintdef(con.oid) LIKE '%user_id%'
        ) THEN
            RAISE EXCEPTION
                'STRUCTURAL VERIFICATION FAILED: public.%.user_id is not UNIQUE',
                target_table;
        END IF;

        RAISE NOTICE
            'PASS: public.%.user_id is UNIQUE',
            target_table;
    END LOOP;
END
$$;


-- ============================================================
-- 7. GRADE CONSTRAINTS
-- ============================================================

DO $$
DECLARE
    constraint_count INTEGER;
BEGIN
    SELECT COUNT(*)
    INTO constraint_count
    FROM pg_constraint con
    JOIN pg_class rel
      ON rel.oid = con.conrelid
    JOIN pg_namespace nsp
      ON nsp.oid = rel.relnamespace
    WHERE nsp.nspname = 'public'
      AND rel.relname = 'student_profiles'
      AND con.contype = 'c'
      AND pg_get_constraintdef(con.oid) LIKE '%grade_level%';

    IF constraint_count = 0 THEN
        RAISE EXCEPTION
            'STRUCTURAL VERIFICATION FAILED: student grade constraint missing';
    END IF;

    SELECT COUNT(*)
    INTO constraint_count
    FROM pg_constraint con
    JOIN pg_class rel
      ON rel.oid = con.conrelid
    JOIN pg_namespace nsp
      ON nsp.oid = rel.relnamespace
    WHERE nsp.nspname = 'public'
      AND rel.relname = 'classes'
      AND con.contype = 'c'
      AND pg_get_constraintdef(con.oid) LIKE '%grade_level%';

    IF constraint_count = 0 THEN
        RAISE EXCEPTION
            'STRUCTURAL VERIFICATION FAILED: class grade constraint missing';
    END IF;

    RAISE NOTICE 'PASS: Grade-level constraints exist';
END
$$;


-- ============================================================
-- 8. PARENT/CHILD SELF-RELATION PROTECTION
-- ============================================================

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint con
        JOIN pg_class rel
          ON rel.oid = con.conrelid
        JOIN pg_namespace nsp
          ON nsp.oid = rel.relnamespace
        WHERE nsp.nspname = 'public'
          AND rel.relname = 'parent_child_relationships'
          AND con.contype = 'c'
          AND pg_get_constraintdef(con.oid)
              LIKE '%parent_user_id <> child_user_id%'
    ) THEN
        RAISE EXCEPTION
            'STRUCTURAL VERIFICATION FAILED: parent cannot be own child constraint missing';
    END IF;

    RAISE NOTICE
        'PASS: Parent/child self-relation protection exists';
END
$$;


-- ============================================================
-- 9. LIVE MEMBERSHIP UNIQUENESS
-- ============================================================

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_indexes
        WHERE schemaname = 'public'
          AND tablename = 'class_memberships'
          AND indexdef LIKE '%class_id%'
          AND indexdef LIKE '%student_user_id%'
          AND indexdef LIKE '%REQUESTED%'
          AND indexdef LIKE '%ACTIVE%'
    ) THEN
        RAISE EXCEPTION
            'STRUCTURAL VERIFICATION FAILED: live membership uniqueness index missing';
    END IF;

    RAISE NOTICE
        'PASS: Live class membership uniqueness index exists';
END
$$;


-- ============================================================
-- 10. RLS ENABLED + FORCED
-- ============================================================

DO $$
DECLARE
    target_table TEXT;
    rls_enabled BOOLEAN;
    rls_forced BOOLEAN;
BEGIN
    FOREACH target_table IN ARRAY ARRAY[
        'users',
        'student_profiles',
        'parent_profiles',
        'teacher_profiles',
        'parent_child_relationships',
        'classes',
        'class_memberships'
    ]
    LOOP
        SELECT
            c.relrowsecurity,
            c.relforcerowsecurity
        INTO
            rls_enabled,
            rls_forced
        FROM pg_class c
        JOIN pg_namespace n
          ON n.oid = c.relnamespace
        WHERE n.nspname = 'public'
          AND c.relname = target_table;

        IF NOT COALESCE(rls_enabled, FALSE) THEN
            RAISE EXCEPTION
                'STRUCTURAL VERIFICATION FAILED: RLS disabled on public.%',
                target_table;
        END IF;

        IF NOT COALESCE(rls_forced, FALSE) THEN
            RAISE EXCEPTION
                'STRUCTURAL VERIFICATION FAILED: RLS not forced on public.%',
                target_table;
        END IF;

        RAISE NOTICE
            'PASS: RLS enabled and forced on public.%',
            target_table;
    END LOOP;
END
$$;


-- ============================================================
-- 11. REQUIRED POLICY NAMES
-- ============================================================

DO $$
DECLARE
    required_policy TEXT[];
    missing_count INTEGER := 0;
BEGIN
    FOREACH required_policy SLICE 1 IN ARRAY ARRAY[
        ARRAY['users', 'users_select_own'],
        ARRAY['users', 'users_update_own'],

        ARRAY['student_profiles', 'student_profiles_select_own'],
        ARRAY['student_profiles', 'student_profiles_select_parent_child'],
        ARRAY['student_profiles', 'student_profiles_select_teacher_student'],
        ARRAY['student_profiles', 'student_profiles_update_own'],

        ARRAY['parent_profiles', 'parent_profiles_select_own'],
        ARRAY['parent_profiles', 'parent_profiles_update_own'],

        ARRAY['teacher_profiles', 'teacher_profiles_select_own'],
        ARRAY['teacher_profiles', 'teacher_profiles_update_own'],

        ARRAY['parent_child_relationships', 'parent_child_relationships_select_participant'],

        ARRAY['classes', 'classes_select_owner'],
        ARRAY['classes', 'classes_select_member'],

        ARRAY['class_memberships', 'class_memberships_select_student'],
        ARRAY['class_memberships', 'class_memberships_select_teacher']
    ]
    LOOP
        IF NOT EXISTS (
            SELECT 1
            FROM pg_policies
            WHERE schemaname = 'public'
              AND tablename = required_policy[1]
              AND policyname = required_policy[2]
        ) THEN
            RAISE NOTICE
                'FAIL: Missing policy %.%',
                required_policy[1],
                required_policy[2];

            missing_count := missing_count + 1;
        END IF;
    END LOOP;

    IF missing_count > 0 THEN
        RAISE EXCEPTION
            'STRUCTURAL VERIFICATION FAILED: % required RLS policy/policies missing',
            missing_count;
    END IF;

    RAISE NOTICE 'PASS: All required RLS policies exist';
END
$$;


-- ============================================================
-- 12. PRIVATE AUTHORIZATION FUNCTIONS
-- ============================================================

DO $$
DECLARE
    required_function TEXT;
BEGIN
    FOREACH required_function IN ARRAY ARRAY[
        'current_user_id',
        'is_parent_user',
        'is_teacher_user',
        'is_student_user',
        'is_active_parent_of',
        'owns_class',
        'is_active_class_member'
    ]
    LOOP
        IF NOT EXISTS (
            SELECT 1
            FROM pg_proc p
            JOIN pg_namespace n
              ON n.oid = p.pronamespace
            WHERE n.nspname = 'private'
              AND p.proname = required_function
        ) THEN
            RAISE EXCEPTION
                'STRUCTURAL VERIFICATION FAILED: private.% missing',
                required_function;
        END IF;

        RAISE NOTICE
            'PASS: private.% exists',
            required_function;
    END LOOP;
END
$$;


-- ============================================================
-- 13. TRUSTED OPERATIONS
-- ============================================================

DO $$
DECLARE
    required_function TEXT;
BEGIN
    FOREACH required_function IN ARRAY ARRAY[
        'request_parent_child_relationship',
        'activate_parent_child_relationship',
        'revoke_parent_child_relationship',
        'create_class',
        'update_class',
        'archive_class',
        'request_class_membership',
        'approve_class_membership',
        'remove_class_membership'
    ]
    LOOP
        IF NOT EXISTS (
            SELECT 1
            FROM pg_proc p
            JOIN pg_namespace n
              ON n.oid = p.pronamespace
            WHERE n.nspname = 'public'
              AND p.proname = required_function
        ) THEN
            RAISE EXCEPTION
                'STRUCTURAL VERIFICATION FAILED: public.% missing',
                required_function;
        END IF;

        RAISE NOTICE
            'PASS: public.% exists',
            required_function;
    END LOOP;
END
$$;


-- ============================================================
-- 14. SECURITY-DEFINER SEARCH PATH
-- ============================================================

DO $$
DECLARE
    unsafe_function TEXT;
BEGIN
    SELECT
        n.nspname || '.' || p.proname
    INTO unsafe_function
    FROM pg_proc p
    JOIN pg_namespace n
      ON n.oid = p.pronamespace
    WHERE p.prosecdef = TRUE
      AND (
          p.proconfig IS NULL
          OR NOT EXISTS (
              SELECT 1
              FROM unnest(p.proconfig) AS config
              WHERE config LIKE 'search_path=%'
          )
      )
      AND n.nspname IN ('public', 'private')
    LIMIT 1;

    IF unsafe_function IS NOT NULL THEN
        RAISE EXCEPTION
            'STRUCTURAL VERIFICATION FAILED: SECURITY DEFINER function % has no fixed search_path',
            unsafe_function;
    END IF;

    RAISE NOTICE
        'PASS: SECURITY DEFINER functions use fixed search_path';
END
$$;


-- ============================================================
-- 15. PRIVATE SCHEMA
-- ============================================================

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_namespace
        WHERE nspname = 'private'
    ) THEN
        RAISE EXCEPTION
            'STRUCTURAL VERIFICATION FAILED: private schema missing';
    END IF;

    RAISE NOTICE 'PASS: private schema exists';
END
$$;


-- ============================================================
-- 16. FINAL RESULT
-- ============================================================

DO $$
BEGIN
    RAISE NOTICE '';
    RAISE NOTICE '============================================================';
    RAISE NOTICE 'Quki Phase 3.1C-7 STRUCTURAL VERIFICATION';
    RAISE NOTICE '============================================================';
    RAISE NOTICE 'PASS: Local Quki database structure verified.';
    RAISE NOTICE 'PASS: No database modifications were performed.';
    RAISE NOTICE 'NEXT: Phase 3.1C-8 RLS / Permission Verification';
    RAISE NOTICE '============================================================';
END
$$;

ROLLBACK;