-- ============================================================
-- Library Management System - Database Initialization Script
-- Target Database: PostgreSQL
-- ============================================================

-- Create Database (run separately if needed)
-- CREATE DATABASE library_db;

-- ============================================================
-- TABLES
-- ============================================================

-- Roles Table
CREATE TABLE IF NOT EXISTS roles (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(20) NOT NULL UNIQUE,
    description VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Users Table
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    phone VARCHAR(20),
    profile_image VARCHAR(255),
    enabled BOOLEAN DEFAULT TRUE,
    account_non_locked BOOLEAN DEFAULT TRUE,
    failed_attempt INT DEFAULT 0,
    lock_time TIMESTAMP,
    last_login TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50),
    deleted_at TIMESTAMP
);

-- User-Roles Junction Table
CREATE TABLE IF NOT EXISTS user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);

-- Authors Table
CREATE TABLE IF NOT EXISTS authors (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    biography TEXT,
    birth_date TIMESTAMP,
    nationality VARCHAR(100),
    image_url VARCHAR(255),
    email VARCHAR(100),
    phone VARCHAR(20),
    website VARCHAR(500),
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP
);

-- Categories Table
CREATE TABLE IF NOT EXISTS categories (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(500),
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP
);

-- Publishers Table
CREATE TABLE IF NOT EXISTS publishers (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    address VARCHAR(255),
    city VARCHAR(100),
    state VARCHAR(100),
    country VARCHAR(100),
    zip_code VARCHAR(20),
    phone VARCHAR(20),
    email VARCHAR(100),
    website VARCHAR(500),
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP
);

-- Books Table
CREATE TABLE IF NOT EXISTS books (
    id BIGSERIAL PRIMARY KEY,
    isbn VARCHAR(20) NOT NULL UNIQUE,
    title VARCHAR(255) NOT NULL,
    author_id BIGINT NOT NULL,
    publisher_id BIGINT NOT NULL,
    category_id BIGINT NOT NULL,
    language VARCHAR(50) NOT NULL,
    edition VARCHAR(50),
    price DECIMAL(10,2) NOT NULL,
    shelf_number VARCHAR(20),
    quantity INTEGER NOT NULL DEFAULT 1,
    available_copies INTEGER NOT NULL DEFAULT 1,
    reserved_copies INTEGER DEFAULT 0,
    description TEXT,
    cover_image VARCHAR(255),
    publication_year INTEGER,
    page_count INTEGER,
    active BOOLEAN DEFAULT TRUE,
    version BIGINT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP,
    FOREIGN KEY (author_id) REFERENCES authors(id),
    FOREIGN KEY (publisher_id) REFERENCES publishers(id),
    FOREIGN KEY (category_id) REFERENCES categories(id)
);

-- Book Issues Table
CREATE TABLE IF NOT EXISTS book_issues (
    id BIGSERIAL PRIMARY KEY,
    book_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    issue_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    due_date TIMESTAMP NOT NULL,
    return_date TIMESTAMP,
    renew_count INT DEFAULT 0,
    last_renewed_date TIMESTAMP,
    status VARCHAR(20) NOT NULL DEFAULT 'ISSUED',
    fine_amount DECIMAL(10,2),
    fine_paid BOOLEAN DEFAULT FALSE,
    fine_paid_date TIMESTAMP,
    notes TEXT,
    version BIGINT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (book_id) REFERENCES books(id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (student_id) REFERENCES users(id)
);

-- Reservations Table
CREATE TABLE IF NOT EXISTS reservations (
    id BIGSERIAL PRIMARY KEY,
    book_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    reservation_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expiry_date TIMESTAMP NOT NULL,
    notification_sent BOOLEAN DEFAULT FALSE,
    queue_position INTEGER,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (book_id) REFERENCES books(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Password Reset Tokens Table
CREATE TABLE IF NOT EXISTS password_reset_tokens (
    id BIGSERIAL PRIMARY KEY,
    token VARCHAR(255) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    expiry_date TIMESTAMP NOT NULL,
    used BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Fines Table
CREATE TABLE IF NOT EXISTS fines (
    id BIGSERIAL PRIMARY KEY,
    book_issue_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    days_overdue INTEGER,
    fine_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    paid_date TIMESTAMP,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (book_issue_id) REFERENCES book_issues(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Notifications Table
CREATE TABLE IF NOT EXISTS notifications (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    message TEXT NOT NULL,
    type VARCHAR(20) NOT NULL,
    is_read BOOLEAN DEFAULT FALSE,
    sent_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    read_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- ============================================================
-- INDEXES
-- ============================================================
CREATE INDEX idx_books_isbn ON books(isbn);
CREATE INDEX idx_books_title ON books(title);
CREATE INDEX idx_books_author_id ON books(author_id);
CREATE INDEX idx_books_category_id ON books(category_id);
CREATE INDEX idx_books_publisher_id ON books(publisher_id);
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_book_issues_book_id ON book_issues(book_id);
CREATE INDEX idx_book_issues_student_id ON book_issues(student_id);
CREATE INDEX idx_book_issues_status ON book_issues(status);
CREATE INDEX idx_book_issues_due_date ON book_issues(due_date);
CREATE INDEX idx_reservations_book_id ON reservations(book_id);
CREATE INDEX idx_reservations_user_id ON reservations(user_id);
CREATE INDEX idx_reservations_status ON reservations(status);
CREATE INDEX idx_fines_user_id ON fines(user_id);
CREATE INDEX idx_fines_book_issue_id ON fines(book_issue_id);
CREATE INDEX idx_notifications_user_id ON notifications(user_id);
CREATE INDEX idx_notifications_is_read ON notifications(is_read);

-- ============================================================
-- SAMPLE DATA
-- ============================================================

-- Insert Roles
INSERT INTO roles (name, description) VALUES
('ROLE_ADMIN', 'System Administrator with full access'),
('ROLE_LIBRARIAN', 'Librarian with book management access'),
('ROLE_STUDENT', 'Student with borrowing privileges');

-- Insert Users (passwords are BCrypt encoded: "password123")
INSERT INTO users (username, email, password, first_name, last_name, phone, enabled) VALUES
('admin', 'admin@library.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'System', 'Admin', '+1234567890', TRUE),
('librarian1', 'librarian1@library.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'John', 'Doe', '+1234567891', TRUE),
('librarian2', 'librarian2@library.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Jane', 'Smith', '+1234567892', TRUE),
('student1', 'student1@library.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Alice', 'Johnson', '+1234567893', TRUE),
('student2', 'student2@library.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Bob', 'Williams', '+1234567894', TRUE),
('student3', 'student3@library.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Charlie', 'Brown', '+1234567895', TRUE);

-- Assign Roles
INSERT INTO user_roles (user_id, role_id) VALUES
(1, 1), -- admin -> ROLE_ADMIN
(2, 2), -- librarian1 -> ROLE_LIBRARIAN
(3, 2), -- librarian2 -> ROLE_LIBRARIAN
(4, 3), -- student1 -> ROLE_STUDENT
(5, 3), -- student2 -> ROLE_STUDENT
(6, 3); -- student3 -> ROLE_STUDENT

-- Insert Authors
INSERT INTO authors (name, biography, nationality) VALUES
('J.K. Rowling', 'British author best known for the Harry Potter series.', 'British'),
('George R.R. Martin', 'American author of epic fantasy series A Song of Ice and Fire.', 'American'),
('J.R.R. Tolkien', 'English writer and philologist, author of The Lord of the Rings.', 'English'),
('Harper Lee', 'American novelist known for To Kill a Mockingbird.', 'American'),
('F. Scott Fitzgerald', 'American novelist known for The Great Gatsby.', 'American'),
('Jane Austen', 'English novelist known for Pride and Prejudice.', 'English'),
('Mark Twain', 'American writer and humorist.', 'American'),
('Stephen King', 'American author of horror, supernatural fiction, and fantasy.', 'American'),
('Agatha Christie', 'English writer known for detective novels.', 'English'),
('Ernest Hemingway', 'American novelist and short story writer.', 'American');

-- Insert Categories
INSERT INTO categories (name, description) VALUES
('Fiction', 'Literary works invented by the imagination'),
('Non-Fiction', 'Factual and informative works'),
('Science Fiction', 'Speculative fiction dealing with futuristic concepts'),
('Fantasy', 'Fiction involving magical or supernatural elements'),
('Mystery', 'Fiction dealing with crime and detection'),
('Romance', 'Fiction focusing on romantic relationships'),
('Thriller', 'Suspenseful fiction with tension and excitement'),
('Biography', 'Accounts of people''s lives'),
('History', 'Historical accounts and analysis'),
('Science', 'Scientific texts and educational material'),
('Technology', 'Technology and computer science books'),
('Philosophy', 'Philosophical works and treatises');

-- Insert Publishers
INSERT INTO publishers (name, address, city, country) VALUES
('Penguin Random House', '1745 Broadway', 'New York', 'USA'),
('HarperCollins', '195 Broadway', 'New York', 'USA'),
('Simon & Schuster', '1230 Avenue of the Americas', 'New York', 'USA'),
('Hachette Book Group', '1290 Avenue of the Americas', 'New York', 'USA'),
('Macmillan Publishers', '120 Broadway', 'New York', 'USA'),
('Oxford University Press', 'Great Clarendon Street', 'Oxford', 'UK'),
('Cambridge University Press', 'University Printing House', 'Cambridge', 'UK'),
('Bloomsbury Publishing', '50 Bedford Square', 'London', 'UK'),
('Scholastic', '557 Broadway', 'New York', 'USA'),
('Vintage Books', '1745 Broadway', 'New York', 'USA');

-- Insert Books
INSERT INTO books (isbn, title, author_id, publisher_id, category_id, language, edition, price, shelf_number, quantity, available_copies, description, publication_year, page_count) VALUES
('9780439708180', 'Harry Potter and the Sorcerer''s Stone', 1, 8, 4, 'English', '1st', 19.99, 'F-001', 5, 5, 'The first book in the Harry Potter series.', 1997, 309),
('9780439358071', 'Harry Potter and the Chamber of Secrets', 1, 8, 4, 'English', '1st', 21.99, 'F-002', 3, 3, 'The second book in the Harry Potter series.', 1998, 341),
('9780439136365', 'Harry Potter and the Prisoner of Azkaban', 1, 8, 4, 'English', '1st', 21.99, 'F-003', 3, 3, 'The third book in the Harry Potter series.', 1999, 435),
('9780553103540', 'A Game of Thrones', 2, 1, 4, 'English', '1st', 29.99, 'F-010', 4, 4, 'First book of A Song of Ice and Fire.', 1996, 694),
('9780544003415', 'The Lord of the Rings: The Fellowship of the Ring', 3, 6, 4, 'English', '2nd', 24.99, 'F-020', 3, 3, 'First volume of The Lord of the Rings.', 1954, 423),
('9780061120084', 'To Kill a Mockingbird', 4, 2, 1, 'English', '50th Anniversary', 14.99, 'F-030', 5, 5, 'A classic of modern American literature.', 1960, 281),
('9780743273565', 'The Great Gatsby', 5, 3, 1, 'English', 'Scribner Edition', 12.99, 'F-035', 4, 4, 'A story of the mysteriously wealthy Jay Gatsby.', 1925, 180),
('9780141439518', 'Pride and Prejudice', 6, 1, 6, 'English', 'Penguin Classics', 9.99, 'F-040', 3, 3, 'A romantic novel of manners.', 1813, 279),
('9780486280615', 'The Adventures of Huckleberry Finn', 7, 1, 1, 'English', 'Dover Edition', 7.99, 'F-045', 2, 2, 'A novel about a boy''s adventures on the Mississippi River.', 1884, 366),
('9781503290563', '1984', 1, 10, 3, 'English', 'Modern Classic', 11.99, 'F-050', 4, 4, 'A dystopian social science fiction novel.', 1949, 328),
('9780451524935', 'Animal Farm', 1, 1, 1, 'English', 'Signet Classic', 8.99, 'F-055', 3, 3, 'A satirical allegorical novella.', 1945, 112),
('9780062315007', 'The Alchemist', 1, 2, 1, 'English', '25th Anniversary', 13.99, 'F-060', 4, 4, 'A novel about following your dreams.', 1988, 197),
('9780316769488', 'The Catcher in the Rye', 1, 3, 1, 'English', 'Classic Edition', 10.99, 'F-065', 2, 2, 'A story about teenage angst.', 1951, 277),
('9780061122415', 'Brave New World', 1, 2, 3, 'English', 'Modern Classic', 11.99, 'F-070', 3, 3, 'A dystopian novel set in London.', 1932, 311),
('9780451205766', 'The Da Vinci Code', 1, 1, 5, 'English', 'Mass Market', 9.99, 'F-075', 5, 5, 'A mystery thriller novel.', 2003, 489),
('9780307474278', 'The Shining', 8, 1, 7, 'English', 'Mass Market', 9.99, 'F-080', 2, 2, 'A horror novel by Stephen King.', 1977, 659),
('9780062073488', 'Murder on the Orient Express', 9, 2, 5, 'English', 'Mass Market', 8.99, 'F-085', 4, 4, 'A Hercule Poirot mystery.', 1934, 256),
('9780684801223', 'The Old Man and the Sea', 10, 3, 1, 'English', 'Scribner Edition', 12.99, 'F-090', 2, 2, 'A short novel about an aging fisherman.', 1952, 127);
