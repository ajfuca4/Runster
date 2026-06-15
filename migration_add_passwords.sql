
ALTER TABLE runners 
ADD COLUMN IF NOT EXISTS password_hash TEXT;

ALTER TABLE runners 
ADD COLUMN IF NOT EXISTS password_salt TEXT;

SELECT column_name, data_type, is_nullable 
FROM information_schema.columns 
WHERE table_name = 'runners' 
AND column_name IN ('password_hash', 'password_salt');



