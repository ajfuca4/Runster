ALTER TABLE avatars
ADD COLUMN IF NOT EXISTS energy INTEGER NOT NULL DEFAULT 50;


ALTER TABLE avatars
DROP CONSTRAINT IF EXISTS energy_range_check;

ALTER TABLE avatars
ADD CONSTRAINT energy_range_check CHECK (energy >= 0 AND energy <= 100);

