-- =======================================================
-- MATH OF THE DEAD - Supabase Custom Levels V2 Migration
-- Safe non-destructive schema update using ADD COLUMN IF NOT EXISTS
-- =======================================================

-- 1. Ensure custom_levels table has name, map_level, share_code, owner_id, created_at, updated_at
ALTER TABLE IF EXISTS public.custom_levels
    ADD COLUMN IF NOT EXISTS name TEXT,
    ADD COLUMN IF NOT EXISTS map_level INTEGER DEFAULT 1,
    ADD COLUMN IF NOT EXISTS share_code TEXT,
    ADD COLUMN IF NOT EXISTS owner_id BIGINT,
    ADD COLUMN IF NOT EXISTS created_at BIGINT,
    ADD COLUMN IF NOT EXISTS updated_at BIGINT;

-- 2. Add Unique Index on share_code for instant lookup by Share Code
CREATE UNIQUE INDEX IF NOT EXISTS idx_custom_levels_share_code
    ON public.custom_levels(share_code);

-- 3. Ensure level_questions table exists with FK constraints and position
CREATE TABLE IF NOT EXISTS public.level_questions (
    level_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    position INTEGER NOT NULL DEFAULT 0,
    PRIMARY KEY (level_id, question_id),
    CONSTRAINT fk_level_questions_level FOREIGN KEY (level_id) REFERENCES public.custom_levels(id) ON DELETE CASCADE,
    CONSTRAINT fk_level_questions_question FOREIGN KEY (question_id) REFERENCES public.questions(id) ON DELETE CASCADE
);

-- 4. Disable Row Level Security (RLS) for unrestricted PostgREST CRUD operations
ALTER TABLE IF EXISTS public.custom_levels DISABLE ROW LEVEL SECURITY;
ALTER TABLE IF EXISTS public.level_questions DISABLE ROW LEVEL SECURITY;
