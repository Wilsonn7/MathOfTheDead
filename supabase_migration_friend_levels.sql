-- =======================================================
-- MATH OF THE DEAD - Supabase friend_levels Table Migration
-- Creates friend_levels table to track imported custom levels per user account
-- =======================================================

CREATE TABLE IF NOT EXISTS public.friend_levels (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    level_id BIGINT NOT NULL,
    added_at BIGINT NOT NULL,
    best_score INTEGER DEFAULT 0,
    best_time INTEGER DEFAULT 0,
    CONSTRAINT unique_user_friend_level UNIQUE (user_id, level_id),
    CONSTRAINT fk_friend_levels_user FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE,
    CONSTRAINT fk_friend_levels_level FOREIGN KEY (level_id) REFERENCES public.custom_levels(id) ON DELETE CASCADE
);

-- Disable Row Level Security (RLS) for unrestricted PostgREST CRUD operations
ALTER TABLE IF EXISTS public.friend_levels DISABLE ROW LEVEL SECURITY;
