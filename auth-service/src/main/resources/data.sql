-- Default admin user (password: admin123 encoded with BCrypt)
INSERT INTO users (username, password, role, full_name, email, enabled) VALUES
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ROLE_ADMIN', 'System Administrator', 'admin@fintrack.com', TRUE);

-- Default regular user (password: user123 encoded with BCrypt)
INSERT INTO users (username, password, role, full_name, email, enabled) VALUES
('user', '$2a$10$xn3LI/AjqicFYZFruSwve.681477XaVNaUQbr1gioaWPn4t1KsnmG', 'ROLE_USER', 'John Doe', 'john@fintrack.com', TRUE);
