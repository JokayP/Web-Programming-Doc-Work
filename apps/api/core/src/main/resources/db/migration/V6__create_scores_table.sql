-- Scores produced by the evaluation engine.
-- One row per attempt; the detailed filler and clarity evidence is stored as JSON text so the
-- results endpoint can rebuild the contract Score object without extra tables.
CREATE TABLE IF NOT EXISTS scores (
    attempt_id             UUID         PRIMARY KEY,
    total                  INTEGER      NOT NULL,
    rank                   VARCHAR(20)  NOT NULL,
    duration_score         INTEGER      NOT NULL,
    filler_score           INTEGER      NOT NULL,
    clarity_score          INTEGER      NOT NULL,
    word_count             INTEGER      NOT NULL,
    fillers_per_100        NUMERIC(7,2) NOT NULL,
    transcript             TEXT         NOT NULL,
    tip                    TEXT         NOT NULL,
    stt_method             VARCHAR(64)  NOT NULL,
    llm_method             VARCHAR(64)  NOT NULL,
    prompt_version         VARCHAR(32)  NOT NULL,
    rubric_version         VARCHAR(32)  NOT NULL,
    fillers_confirmed_json TEXT         NOT NULL,
    clarity_json           TEXT         NOT NULL,
    created_at             TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT fk_scores_attempt FOREIGN KEY (attempt_id) REFERENCES attempts (id) ON DELETE CASCADE,
    CONSTRAINT chk_scores_total CHECK (total BETWEEN 0 AND 100),
    CONSTRAINT chk_scores_rank CHECK (rank IN
        ('IRON', 'BRONZE', 'SILVER', 'GOLD', 'PLATINUM', 'DIAMOND'))
);

CREATE INDEX IF NOT EXISTS idx_scores_created_at ON scores (created_at DESC);
