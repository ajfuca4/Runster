ALTER TABLE run_activities
DROP CONSTRAINT IF EXISTS source_check;

ALTER TABLE run_activities 
ADD CONSTRAINT source_check CHECK (source IN ('STRAVA', 'MANUAL'));

SELECT 
    conname AS constraint_name,
    pg_get_constraintdef(oid) AS constraint_definition
FROM pg_constraint
WHERE conrelid = 'run_activities'::regclass
AND conname = 'source_check';

