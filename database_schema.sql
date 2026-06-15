-- This file was made with the help of the AI GPT Generated code (and edited by me), This is my official declaration - Gurjot Kooner

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Runners table
CREATE TABLE IF NOT EXISTS runners (
    id TEXT PRIMARY KEY,
    display_name TEXT NOT NULL,
    strava_athlete_id BIGINT,
    weekly_goal_km DOUBLE PRECISION NOT NULL DEFAULT 10.0,
    password_hash TEXT,
    password_salt TEXT
);

-- Avatars table
CREATE TABLE IF NOT EXISTS avatars (
    user_id TEXT PRIMARY KEY,
    level INTEGER NOT NULL DEFAULT 1,
    xp INTEGER NOT NULL DEFAULT 0,
    happiness REAL NOT NULL DEFAULT 100.0,
    mood TEXT NOT NULL DEFAULT 'NEUTRAL',
    last_updated TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    avatar_number INTEGER NOT NULL DEFAULT 1,
    energy INTEGER NOT NULL DEFAULT 50,
    CONSTRAINT mood_check CHECK (mood IN ('TIRED', 'NEUTRAL', 'HAPPY')),
    CONSTRAINT energy_range_check CHECK (energy >= 0 AND energy <= 100)
);

-- Run Activities table
CREATE TABLE IF NOT EXISTS run_activities (
    id TEXT PRIMARY KEY,
    user_id TEXT NOT NULL,
    source TEXT NOT NULL DEFAULT 'STRAVA',
    start_time_utc TIMESTAMPTZ NOT NULL,
    distance_km DOUBLE PRECISION NOT NULL,
    moving_time_min INTEGER NOT NULL,
    CONSTRAINT source_check CHECK (source IN ('STRAVA', 'MANUAL')),
    FOREIGN KEY (user_id) REFERENCES runners(id) ON DELETE CASCADE
);

-- Weekly Goals table
CREATE TABLE IF NOT EXISTS weekly_goals (
    user_id TEXT NOT NULL,
    week_start DATE NOT NULL,
    target_km DOUBLE PRECISION NOT NULL,
    completed_km DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    status TEXT NOT NULL DEFAULT 'BEHIND',
    PRIMARY KEY (user_id, week_start),
    CONSTRAINT status_check CHECK (status IN ('BEHIND', 'ON_TRACK', 'ACHIEVED')),
    FOREIGN KEY (user_id) REFERENCES runners(id) ON DELETE CASCADE
);

-- Streaks table
CREATE TABLE IF NOT EXISTS streaks (
    user_id TEXT PRIMARY KEY,
    current_days INTEGER NOT NULL DEFAULT 0,
    longest_days INTEGER NOT NULL DEFAULT 0,
    last_run_date DATE,
    FOREIGN KEY (user_id) REFERENCES runners(id) ON DELETE CASCADE
);

-- Friendships table (many-to-many relationship)
CREATE TABLE IF NOT EXISTS friendships (
    user_id_a TEXT NOT NULL,
    user_id_b TEXT NOT NULL,
    PRIMARY KEY (user_id_a, user_id_b),
    CONSTRAINT friendship_check CHECK (user_id_a < user_id_b),
    FOREIGN KEY (user_id_a) REFERENCES runners(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id_b) REFERENCES runners(id) ON DELETE CASCADE
);

-- Challenges table (for competitive challenges between friends)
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
    CONSTRAINT challenge_status_check CHECK (status IN ('PENDING', 'ACTIVE', 'COMPLETED', 'DECLINED', 'CANCELLED')),
    FOREIGN KEY (challenger_id) REFERENCES runners(id) ON DELETE CASCADE,
    FOREIGN KEY (challenged_id) REFERENCES runners(id) ON DELETE CASCADE,
    FOREIGN KEY (winner_id) REFERENCES runners(id) ON DELETE SET NULL
);

-- Create indexes for better performance
CREATE INDEX IF NOT EXISTS idx_run_activities_user_id ON run_activities(user_id);
CREATE INDEX IF NOT EXISTS idx_run_activities_start_time ON run_activities(start_time_utc);
CREATE INDEX IF NOT EXISTS idx_weekly_goals_user_id ON weekly_goals(user_id);
CREATE INDEX IF NOT EXISTS idx_weekly_goals_week_start ON weekly_goals(week_start);
CREATE INDEX IF NOT EXISTS idx_friendships_user_a ON friendships(user_id_a);
CREATE INDEX IF NOT EXISTS idx_friendships_user_b ON friendships(user_id_b);
CREATE INDEX IF NOT EXISTS idx_challenges_challenger_id ON challenges(challenger_id);
CREATE INDEX IF NOT EXISTS idx_challenges_challenged_id ON challenges(challenged_id);
CREATE INDEX IF NOT EXISTS idx_challenges_status ON challenges(status);

