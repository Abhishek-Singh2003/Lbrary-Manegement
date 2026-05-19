-- Extend member status enum to include INACTIVE
ALTER TABLE members
    MODIFY COLUMN status ENUM ('ACTIVE', 'INACTIVE', 'SUSPENDED', 'EXPIRED') NOT NULL DEFAULT 'ACTIVE';

-- Index for status-based filtering and search
CREATE INDEX idx_members_status ON members (status);
CREATE INDEX idx_members_name   ON members (name);
CREATE INDEX idx_members_email  ON members (email);
