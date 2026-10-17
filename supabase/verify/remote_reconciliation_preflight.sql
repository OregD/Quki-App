SELECT
    n.nspname AS schema_name,
    p.proname AS function_name,
    pg_get_function_identity_arguments(p.oid) AS arguments,
    p.prosecdef AS security_definer,
    p.proconfig AS function_settings
FROM pg_proc p
JOIN pg_namespace n ON n.oid = p.pronamespace
WHERE (n.nspname = 'private' AND p.proname = 'set_updated_at')
   OR (n.nspname = 'public' AND p.proname = 'rls_auto_enable')
ORDER BY n.nspname, p.proname;

SELECT
    n.nspname AS schema_name,
    c.relname AS table_name,
    t.tgname AS trigger_name,
    pg_get_triggerdef(t.oid) AS trigger_definition
FROM pg_trigger t
JOIN pg_class c ON c.oid = t.tgrelid
JOIN pg_namespace n ON n.oid = c.relnamespace
WHERE NOT t.tgisinternal
  AND n.nspname = 'public'
  AND c.relname IN (
      'users',
      'student_profiles',
      'parent_profiles',
      'teacher_profiles',
      'parent_child_relationships',
      'classes',
      'class_memberships'
  )
ORDER BY c.relname, t.tgname;
