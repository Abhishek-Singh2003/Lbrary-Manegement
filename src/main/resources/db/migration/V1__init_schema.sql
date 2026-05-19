CREATE TABLE IF NOT EXISTS books
(
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    title            VARCHAR(255)                                                              NOT NULL,
    author           VARCHAR(255)                                                              NOT NULL,
    isbn             VARCHAR(20)                                                               NOT NULL UNIQUE,
    total_copies     INT                                                                       NOT NULL,
    available_copies INT                                                                       NOT NULL,
    category         ENUM ('FICTION','NON_FICTION','SCIENCE','TECHNOLOGY','HISTORY','BIOGRAPHY','CHILDREN') NOT NULL,
    created_at       DATETIME(6)                                                               NOT NULL,
    updated_at       DATETIME(6)
);

CREATE TABLE IF NOT EXISTS members
(
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(255)                    NOT NULL,
    email      VARCHAR(255)                    NOT NULL UNIQUE,
    phone      VARCHAR(15)                     NOT NULL,
    status     ENUM ('ACTIVE','SUSPENDED','EXPIRED') NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME(6)                     NOT NULL,
    updated_at DATETIME(6)
);

CREATE TABLE IF NOT EXISTS borrow_records
(
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    book_id     BIGINT                              NOT NULL,
    member_id   BIGINT                              NOT NULL,
    borrow_date DATE                                NOT NULL,
    due_date    DATE                                NOT NULL,
    return_date DATE,
    status      ENUM ('BORROWED','RETURNED','OVERDUE') NOT NULL DEFAULT 'BORROWED',
    created_at  DATETIME(6)                         NOT NULL,
    updated_at  DATETIME(6),
    CONSTRAINT fk_borrow_book FOREIGN KEY (book_id) REFERENCES books (id),
    CONSTRAINT fk_borrow_member FOREIGN KEY (member_id) REFERENCES members (id)
);
