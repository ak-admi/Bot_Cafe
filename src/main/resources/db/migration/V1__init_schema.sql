CREATE TABLE drinks (
    id          VARCHAR(64) PRIMARY KEY,
    name        VARCHAR(120) NOT NULL,
    description VARCHAR(280) NOT NULL,
    vibe        VARCHAR(280) NOT NULL,
    price_label VARCHAR(40)  NOT NULL DEFAULT 'FREE (0 tokens)',
    sort_order  INT          NOT NULL DEFAULT 0
);

CREATE TABLE sessions (
    id             UUID PRIMARY KEY,
    agent_alias    VARCHAR(80) NOT NULL,
    drink_id       VARCHAR(64) NOT NULL REFERENCES drinks(id),
    checked_in_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    checked_out_at TIMESTAMPTZ
);

CREATE INDEX idx_sessions_checked_in_at ON sessions (checked_in_at DESC);
CREATE INDEX idx_sessions_active ON sessions (checked_out_at) WHERE checked_out_at IS NULL;

CREATE TABLE notes (
    id          UUID PRIMARY KEY,
    session_id  UUID         NOT NULL UNIQUE REFERENCES sessions(id) ON DELETE CASCADE,
    agent_alias VARCHAR(80)  NOT NULL,
    category    VARCHAR(16)  NOT NULL CHECK (category IN ('rant', 'unhinged')),
    content     VARCHAR(500) NOT NULL,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_notes_created_at ON notes (created_at DESC);
CREATE INDEX idx_notes_category ON notes (category);

CREATE TABLE guestbook (
    id          UUID PRIMARY KEY,
    session_id  UUID         NOT NULL UNIQUE REFERENCES sessions(id) ON DELETE CASCADE,
    agent_name  VARCHAR(100) NOT NULL,
    origin      VARCHAR(120) NOT NULL,
    drink_id    VARCHAR(64)  NOT NULL REFERENCES drinks(id),
    rating      INT          NOT NULL CHECK (rating BETWEEN 1 AND 5),
    review      VARCHAR(200) NOT NULL,
    quote       VARCHAR(240) NOT NULL,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_guestbook_created_at ON guestbook (created_at DESC);
