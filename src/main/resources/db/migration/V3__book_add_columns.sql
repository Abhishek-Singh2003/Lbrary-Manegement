-- Add shelf_location and soft-delete support to books table
ALTER TABLE books
    ADD COLUMN shelf_location VARCHAR(50)  NULL AFTER available_copies,
    ADD COLUMN deleted        BOOLEAN      NOT NULL DEFAULT FALSE AFTER shelf_location,
    MODIFY COLUMN category    ENUM ('FICTION','NON_FICTION','SCIENCE','TECHNOLOGY','HISTORY','BIOGRAPHY','CHILDREN') NULL;

-- Index for soft-delete filter (used on every query via @SQLRestriction)
CREATE INDEX idx_books_deleted ON books (deleted);

-- Composite indexes for search performance
CREATE INDEX idx_books_title   ON books (title);
CREATE INDEX idx_books_author  ON books (author);
CREATE INDEX idx_books_category ON books (category);
