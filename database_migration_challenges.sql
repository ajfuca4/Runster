CREATE TABLE IF NOT EXISTS challenges (
    id TEXT PRIMARY KEY,
    challenger_id TEXT NOT NULL,
    challenged_id TEXT NOT NULL,
    challenge_type TEXT NOT NULL DEFAULT 'DISTANCE',
    target_value DOUBLE PRECISION NOT NULL,
    challenger_progress DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    challenged_progress DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    status TEXT NOT NULL DEFAULT 'PENDING',
    winner_id TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    start_date TIMESTAMPTZ,
    end_date TIMESTAMPTZ,
    duration_days INTEGER NOT NULL DEFAULT 7,
    challenger_name TEXT,
    challenged_name TEXT,
    challenger_avatar INTEGER NOT NULL DEFAULT 1,
    challenged_avatar INTEGER NOT NULL DEFAULT 1,
    CONSTRAINT challenge_type_check CHECK (challenge_type IN ('DISTANCE', 'DURATION', 'RUNS_COUNT', 'STREAK')),
    CONSTRAINT status_check CHECK (status IN ('PENDING', 'ACTIVE', 'COMPLETED', 'DECLINED', 'CANCELLED')),
    FOREIGN KEY (challenger_id) REFERENCES runners(id) ON DELETE CASCADE,
    FOREIGN KEY (challenged_id) REFERENCES runners(id) ON DELETE CASCADE,
    FOREIGN KEY (winner_id) REFERENCES runners(id) ON DELETE SET NULL
);

CREATE INDEX IF NOT EXISTS idx_challenges_challenger_id ON challenges(challenger_id);
CREATE INDEX IF NOT EXISTS idx_challenges_challenged_id ON challenges(challenged_id);
CREATE INDEX IF NOT EXISTS idx_challenges_status ON challenges(status);
CREATE INDEX IF NOT EXISTS idx_challenges_created_at ON challenges(created_at);


ALTER TABLE challenges ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Users can view their challenges" ON challenges
    FOR SELECT
    USING (auth.uid()::text = challenger_id OR auth.uid()::text = challenged_id);

CREATE POLICY "Users can create challenges" ON challenges
    FOR INSERT
    WITH CHECK (auth.uid()::text = challenger_id);

CREATE POLICY "Users can update their challenges" ON challenges
    FOR UPDATE
    USING (auth.uid()::text = challenger_id OR auth.uid()::text = challenged_id);

CREATE POLICY "Users can delete their pending challenges" ON challenges
    FOR DELETE
    USING (auth.uid()::text = challenger_id AND status = 'PENDING');

CREATE OR REPLACE VIEW challenge_details AS
SELECT 
    c.*,
    r1.display_name as challenger_display_name,
    r2.display_name as challenged_display_name,
    a1.avatar_number as challenger_avatar_number,
    a2.avatar_number as challenged_avatar_number
FROM challenges c
LEFT JOIN runners r1 ON c.challenger_id = r1.id
LEFT JOIN runners r2 ON c.challenged_id = r2.id
LEFT JOIN avatars a1 ON c.challenger_id = a1.user_id
LEFT JOIN avatars a2 ON c.challenged_id = a2.user_id;

