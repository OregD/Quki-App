-- ============================================================
-- Quki Phase 3.1C-8
-- Permission / Grant Verification
--
-- Purpose:
--   Verify that the authenticated client has only the intended
--   database privileges.
--
-- Read-only verification.
-- No data is modified.
-- ============================================================

BEGIN;

-- ============================================================
-- 1. Authenticated table privilege verification
-- ============================================================

DO $$
DECLARE
    unexpected_count INTEGER;
BEGIN
    SELECT COUNT(*)
    INTO unexpected_count
    FROM information_schema.role_table_grants
    WHERE grantee = 'authenticated'
      AND table_schema = 'public'
      AND table_name IN (
          'users',
          'student_profiles',
          'parent_profiles',
          'teacher_profiles',
          'parent_child_relationships',
          'classes',
          'class_memberships'
      )
      AND privilege_type IN (
          'INSERT',
          'DELETE',
          'TRUNCATE',
          'REFERENCES',
          'TRIGGER'
      );

    IF unexpected_count <> 0 THEN
        RAISE EXCEPTION
            'FAIL: authenticated has unexpected table privileges: %',
            unexpected_count;
    END IF;
END
$$;


-- ============================================================
-- 2. Allowed UPDATE columns
-- ============================================================

DO $$
DECLARE
    update_count INTEGER;
BEGIN
    SELECT COUNT(*)
    INTO update_count
    FROM information_schema.column_privileges
    WHERE grantee = 'authenticated'
      AND table_schema = 'public'
      AND privilege_type = 'UPDATE';

    IF update_count <> 2 THEN
        RAISE EXCEPTION
            'FAIL: expected exactly 2 authenticated UPDATE column privileges, found %',
            update_count;
    END IF;
END
$$;


-- ============================================================
-- 3. Verify users.display_name is writable
-- ============================================================

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.column_privileges
        WHERE grantee = 'authenticated'
          AND table_schema = 'public'
          AND table_name = 'users'
          AND column_name = 'display_name'
          AND privilege_type = 'UPDATE'
    ) THEN
        RAISE EXCEPTION
            'FAIL: users.display_name UPDATE privilege is missing';
    END IF;
END
$$;


-- ============================================================
-- 4. Verify student_profiles.school_name is writable
-- ============================================================

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.column_privileges
        WHERE grantee = 'authenticated'
          AND table_schema = 'public'
          AND table_name = 'student_profiles'
          AND column_name = 'school_name'
          AND privilege_type = 'UPDATE'
    ) THEN
        RAISE EXCEPTION
            'FAIL: student_profiles.school_name UPDATE privilege is missing';
    END IF;
END
$$;


-- ============================================================
-- 5. Verify protected users columns are NOT writable
-- ============================================================

DO $$
DECLARE
    protected_update_count INTEGER;
BEGIN
    SELECT COUNT(*)
    INTO protected_update_count
    FROM information_schema.column_privileges
    WHERE grantee = 'authenticated'
      AND table_schema = 'public'
      AND table_name = 'users'
      AND privilege_type = 'UPDATE'
      AND column_name IN (
          'id',
          'auth_user_id',
          'account_status',
          'created_at',
          'updated_at',
          'deleted_at'
      );

    IF protected_update_count <> 0 THEN
        RAISE EXCEPTION
            'FAIL: protected users columns are writable: %',
            protected_update_count;
    END IF;
END
$$;


-- ============================================================
-- 6. Verify protected student columns are NOT writable
-- ============================================================

DO $$
DECLARE
    protected_update_count INTEGER;
BEGIN
    SELECT COUNT(*)
    INTO protected_update_count
    FROM information_schema.column_privileges
    WHERE grantee = 'authenticated'
      AND table_schema = 'public'
      AND table_name = 'student_profiles'
      AND privilege_type = 'UPDATE'
      AND column_name IN (
          'id',
          'user_id',
          'grade_level',
          'created_at',
          'updated_at'
      );

    IF protected_update_count <> 0 THEN
        RAISE EXCEPTION
            'FAIL: protected student profile columns are writable: %',
            protected_update_count;
    END IF;
END
$$;


-- ============================================================
-- 7. Verify parent and teacher profiles are not writable
-- ============================================================

DO $$
DECLARE
    profile_update_count INTEGER;
BEGIN
    SELECT COUNT(*)
    INTO profile_update_count
    FROM information_schema.column_privileges
    WHERE grantee = 'authenticated'
      AND table_schema = 'public'
      AND table_name IN (
          'parent_profiles',
          'teacher_profiles'
      )
      AND privilege_type = 'UPDATE';

    IF profile_update_count <> 0 THEN
        RAISE EXCEPTION
            'FAIL: parent/teacher profile columns are writable: %',
            profile_update_count;
    END IF;
END
$$;


-- ============================================================
-- 8. Verify relationship/class/membership tables are not
--    directly writable
-- ============================================================

DO $$
DECLARE
    protected_update_count INTEGER;
BEGIN
    SELECT COUNT(*)
    INTO protected_update_count
    FROM information_schema.column_privileges
    WHERE grantee = 'authenticated'
      AND table_schema = 'public'
      AND table_name IN (
          'parent_child_relationships',
          'classes',
          'class_memberships'
      )
      AND privilege_type IN (
          'INSERT',
          'UPDATE',
          'DELETE'
      );

    IF protected_update_count <> 0 THEN
        RAISE EXCEPTION
            'FAIL: protected relationship/class tables have direct write privileges: %',
            protected_update_count;
    END IF;
END
$$;


-- ============================================================
-- 9. Verify anonymous role has no table privileges
-- ============================================================

DO $$
DECLARE
    anon_privilege_count INTEGER;
BEGIN
    SELECT COUNT(*)
    INTO anon_privilege_count
    FROM information_schema.role_table_grants
    WHERE grantee = 'anon'
      AND table_schema = 'public'
      AND table_name IN (
          'users',
          'student_profiles',
          'parent_profiles',
          'teacher_profiles',
          'parent_child_relationships',
          'classes',
          'class_memberships'
      );

    IF anon_privilege_count <> 0 THEN
        RAISE EXCEPTION
            'FAIL: anon has public table privileges: %',
            anon_privilege_count;
    END IF;
END
$$;


-- ============================================================
-- 10. Verify trusted operations remain executable
-- ============================================================

DO $$
DECLARE
    missing_count INTEGER;
BEGIN
    SELECT COUNT(*)
    INTO missing_count
    FROM (
        VALUES
            ('request_parent_child_relationship(uuid)'),
            ('activate_parent_child_relationship(uuid)'),
            ('revoke_parent_child_relationship(uuid)'),
            ('create_class(text,smallint,text)'),
            ('update_class(uuid,text,smallint,text)'),
            ('archive_class(uuid)'),
            ('request_class_membership(uuid)'),
            ('approve_class_membership(uuid)'),
            ('remove_class_membership(uuid)')
    ) AS required_functions(signature)
    WHERE NOT EXISTS (
        SELECT 1
        FROM pg_proc p
        JOIN pg_namespace n
          ON n.oid = p.pronamespace
        WHERE n.nspname = 'public'
          AND p.oid::regprocedure::text = required_functions.signature
    );

    IF missing_count <> 0 THEN
        RAISE EXCEPTION
            'FAIL: trusted operation functions are missing: %',
            missing_count;
    END IF;
END
$$;


-- ============================================================
-- FINAL
-- ============================================================
DO $$
BEGIN
    RAISE NOTICE
        'PASS: Quki Phase 3.1C-8 permission configuration verified.';
END
$$;

ROLLBACK;