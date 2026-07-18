-- STEP 4: Create tables for the Library Management System.
-- Run create_database.sql before running this script.

USE library_db;

CREATE TABLE IF NOT EXISTS books (
    book_id INT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(100) NOT NULL,
    author VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    isbn VARCHAR(20) NOT NULL UNIQUE,
    quantity INT NOT NULL,
    available_quantity INT NOT NULL,

    CONSTRAINT chk_books_quantity
        CHECK (quantity >= 0),

    CONSTRAINT chk_books_available_quantity
        CHECK (available_quantity >= 0 AND available_quantity <= quantity)
);

CREATE TABLE IF NOT EXISTS members (
    member_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(15) NOT NULL UNIQUE,
    address VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS issued_books (
    issue_id INT PRIMARY KEY AUTO_INCREMENT,
    book_id INT NOT NULL,
    member_id INT NOT NULL,
    issue_date DATE NOT NULL,
    due_date DATE NOT NULL,
    return_date DATE,
    fine DECIMAL(10, 2) NOT NULL DEFAULT 0.00,

    CONSTRAINT fk_issued_books_book
        FOREIGN KEY (book_id)
        REFERENCES books(book_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT fk_issued_books_member
        FOREIGN KEY (member_id)
        REFERENCES members(member_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT chk_issued_books_dates
        CHECK (due_date >= issue_date),

    CONSTRAINT chk_issued_books_return_date
        CHECK (return_date IS NULL OR return_date >= issue_date),

    CONSTRAINT chk_issued_books_fine
        CHECK (fine >= 0)
);
