
```mermaid
erDiagram
    RUNNER {
        text id PK
        text display_name
        bigint strava_athlete_id
        double weekly_goal_km
        text password_hash
        text password_salt
    }
    
    AVATAR {
        text user_id PK,FK
        int level
        int xp
        real happiness
        text mood
        timestamptz last_updated
        int avatar_number
        int energy
    }
    
    RUN_ACTIVITY {
        text id PK
        text user_id FK
        text source
        timestamptz start_time_utc
        double distance_km
        int moving_time_min
    }
    
    WEEKLY_GOAL {
        text user_id PK,FK
        date week_start PK
        double target_km
        double completed_km
        text status
    }
    
    STREAK {
        text user_id PK,FK
        int current_days
        int longest_days
        date last_run_date
    }
    
    FRIENDSHIP {
        text user_id_a PK,FK
        text user_id_b PK,FK
    }
    
    CHALLENGE {
        text id PK
        text challenger_id FK
        text challenged_id FK
        text challenge_type
        double target_value
        double challenger_progress
        double challenged_progress
        text status
        text winner_id FK
        timestamptz created_at
        timestamptz start_date
        timestamptz end_date
        int duration_days
        text challenger_name
        text challenged_name
        int challenger_avatar
        int challenged_avatar
    }

    RUNNER ||--|| AVATAR : "has"
    RUNNER ||--|| STREAK : "has"
    RUNNER ||--o{ RUN_ACTIVITY : "logs"
    RUNNER ||--o{ WEEKLY_GOAL : "sets"
    RUNNER ||--o{ FRIENDSHIP : "participates as A"
    RUNNER ||--o{ FRIENDSHIP : "participates as B"
    RUNNER ||--o{ CHALLENGE : "creates as challenger"
    RUNNER ||--o{ CHALLENGE : "receives as challenged"
    RUNNER |o--o{ CHALLENGE : "wins"
  ```