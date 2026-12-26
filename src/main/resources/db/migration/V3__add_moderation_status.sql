ALTER TABLE notes
    ADD COLUMN status VARCHAR(16) NOT NULL DEFAULT 'PENDING'
        CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED'));

CREATE INDEX idx_notes_status_created_at ON notes (status, created_at DESC);

ALTER TABLE guestbook
    ADD COLUMN status VARCHAR(16) NOT NULL DEFAULT 'PENDING'
        CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED'));

CREATE INDEX idx_guestbook_status_created_at ON guestbook (status, created_at DESC);
