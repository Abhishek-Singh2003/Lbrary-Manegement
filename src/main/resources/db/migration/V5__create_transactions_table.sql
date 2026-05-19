-- Migrate borrow_records → transactions
-- Step 1: Create the new transactions table with correct column names and types
CREATE TABLE IF NOT EXISTS transactions
(
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    book_id     BIGINT                                    NOT NULL,
    member_id   BIGINT                                    NOT NULL,
    issued_at   DATETIME(6)                               NOT NULL,
    due_date    DATETIME(6)                               NOT NULL,
    returned_at DATETIME(6)                               NULL,
    status      ENUM ('ISSUED', 'RETURNED', 'OVERDUE')    NOT NULL DEFAULT 'ISSUED',
    created_at  DATETIME(6)                               NOT NULL,
    updated_at  DATETIME(6)                               NULL,
    CONSTRAINT fk_txn_book   FOREIGN KEY (book_id)   REFERENCES books (id),
    CONSTRAINT fk_txn_member FOREIGN KEY (member_id) REFERENCES members (id)
);

-- Step 2: Migrate existing borrow_records data, mapping old status values to new ones
INSERT INTO transactions (book_id, member_id, issued_at, due_date, returned_at, status, created_at, updated_at)
SELECT
    book_id,
    member_id,
    CAST(borrow_date AS DATETIME),
    CAST(due_date    AS DATETIME),
    CAST(return_date AS DATETIME),
    CASE status
        WHEN 'BORROWED' THEN 'ISSUED'
        WHEN 'RETURNED' THEN 'RETURNED'
        WHEN 'OVERDUE'  THEN 'OVERDUE'
    END,
    created_at,
    updated_at
FROM borrow_records;

-- Step 3: Performance indexes
CREATE INDEX idx_txn_member_id ON transactions (member_id);
CREATE INDEX idx_txn_book_id   ON transactions (book_id);
CREATE INDEX idx_txn_status    ON transactions (status);
CREATE INDEX idx_txn_due_date  ON transactions (due_date);
