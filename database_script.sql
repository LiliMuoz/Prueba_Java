-- LibroNova Database Script
-- Creates database and tables for library management system

-- Create database
CREATE DATABASE IF NOT EXISTS libronova_db;
USE libronova_db;

-- Create book table
CREATE TABLE IF NOT EXISTS book (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    author VARCHAR(100) NOT NULL,
    isbn VARCHAR(30) UNIQUE NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Create member table
CREATE TABLE IF NOT EXISTS member (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE,
    phone VARCHAR(20),
    active BOOLEAN DEFAULT TRUE,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Create user table (for login system)
CREATE TABLE IF NOT EXISTS user (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    member_id INT NULL,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_user_member FOREIGN KEY (member_id) REFERENCES member(id) ON DELETE SET NULL
);

-- Create loan table
CREATE TABLE IF NOT EXISTS loan (
    id INT AUTO_INCREMENT PRIMARY KEY,
    book_id INT NOT NULL,
    member_id INT NOT NULL,
    loan_date DATE NOT NULL,
    return_date DATE,
    due_date DATE NOT NULL,
    returned BOOLEAN DEFAULT FALSE,
    fine_amount DECIMAL(10,2) DEFAULT 0.00,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (book_id) REFERENCES book(id) ON DELETE CASCADE,
    FOREIGN KEY (member_id) REFERENCES member(id) ON DELETE CASCADE
);

-- Insert sample data for testing

-- Sample books
INSERT INTO book (title, author, isbn, stock) VALUES
('Java Programming Fundamentals', 'John Smith', '978-0131234567', 5),
('Database Design Principles', 'Maria Garcia', '978-0132345678', 3),
('Software Engineering Basics', 'David Johnson', '978-0133456789', 4),
('Web Development Guide', 'Sarah Wilson', '978-0134567890', 2),
('Data Structures and Algorithms', 'Michael Brown', '978-0135678901', 6);

-- Sample members
INSERT INTO member (name, email, phone) VALUES
('Ana Rodriguez', 'ana.rodriguez@email.com', '555-0101'),
('Carlos Mendez', 'carlos.mendez@email.com', '555-0102'),
('Laura Martinez', 'laura.martinez@email.com', '555-0103'),
('Pedro Gonzalez', 'pedro.gonzalez@email.com', '555-0104'),
('Isabel Lopez', 'isabel.lopez@email.com', '555-0105');

-- Sample users (admin and regular user)
-- Note: These sample users are linked to existing members
-- New users registered through the system will have member_id automatically assigned
INSERT INTO user (username, password, role, member_id) VALUES
('admin', 'admin123', 'ADMIN', 1),      -- Linked to Ana Rodriguez
('user', 'user123', 'USER', 2),         -- Linked to Carlos Mendez
('librarian', 'lib123', 'LIBRARIAN', 3); -- Linked to Laura Martinez

-- Sample loans
INSERT INTO loan (book_id, member_id, loan_date, due_date) VALUES
(1, 1, '2024-01-15', '2024-02-15'),
(2, 2, '2024-01-20', '2024-02-20'),
(3, 3, '2024-01-25', '2024-02-25');

-- Create indexes for better performance
CREATE INDEX idx_book_isbn ON book(isbn);
CREATE INDEX idx_member_email ON member(email);
CREATE INDEX idx_user_username ON user(username);
CREATE INDEX idx_user_member ON user(member_id);
CREATE INDEX idx_loan_member ON loan(member_id);
CREATE INDEX idx_loan_book ON loan(book_id);
CREATE INDEX idx_loan_returned ON loan(returned);

-- Show tables created
SHOW TABLES;

-- Display sample data
SELECT 'Books:' as Table_Name;
SELECT * FROM book;

SELECT 'Members:' as Table_Name;
SELECT * FROM member;

SELECT 'Users:' as Table_Name;
SELECT * FROM user;

SELECT 'Loans:' as Table_Name;
SELECT * FROM loan;

