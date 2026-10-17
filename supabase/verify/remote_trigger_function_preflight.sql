-- 1. Inspect the timestamp trigger function, if it exists.
SELECT
    n.nspname AS schema_name,
    p.proname AS function_name,
    pg_get_functiondef(p.oid) AS function_definition
FROM pg_proc p
JOIN pg_namespace n
    ON n.oid = p.pronamespace
WHERE n.nspname = 'private'
  AND p.proname = 'set_updated_at';

-- 2. Inspect the existing automatic RLS event trigger.
-- PostgreSQL stores the trigger's function reference in
-- pg_event_trigger.evtfoid, not evtfname.
SELECT
    evtname AS event_trigger_name,
    evtevent AS event_name,
    evtenabled AS enabled_status,
    evttags AS command_tags,
    evtfoid::regprocedure AS function_name
FROM pg_event_trigger
WHERE evtname = 'ensure_rls';
