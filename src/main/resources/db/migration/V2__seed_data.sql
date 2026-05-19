INSERT INTO books (title, author, isbn, total_copies, available_copies, category, created_at)
VALUES ('Clean Code', 'Robert C. Martin', '978-0132350884', 5, 5, 'TECHNOLOGY', NOW()),
       ('The Pragmatic Programmer', 'Andrew Hunt', '978-0201616224', 3, 3, 'TECHNOLOGY', NOW()),
       ('To Kill a Mockingbird', 'Harper Lee', '978-0061935466', 4, 4, 'FICTION', NOW()),
       ('A Brief History of Time', 'Stephen Hawking', '978-0553380163', 2, 2, 'SCIENCE', NOW());

INSERT INTO members (name, email, phone, status, created_at)
VALUES ('Alice Johnson', 'alice@example.com', '+1234567890', 'ACTIVE', NOW()),
       ('Bob Smith', 'bob@example.com', '+0987654321', 'ACTIVE', NOW());
