CREATE SCHEMA IF NOT EXISTS slots_db;
USE slots_db;

-- Time slots table
CREATE TABLE available_slots (
                                 id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                 start_time DATETIME NOT NULL,
                                 end_time DATETIME NOT NULL,
                                 is_reserved BOOLEAN DEFAULT FALSE
);

-- Sample time slots
INSERT INTO available_slots (start_time, end_time, is_reserved) VALUES
                                                                    ('2024-12-29 09:00:00', '2024-12-29 10:00:00', FALSE),
                                                                    ('2024-12-29 10:00:00', '2024-12-29 11:00:00', FALSE),
                                                                    ('2024-12-29 11:00:00', '2024-12-29 12:00:00', FALSE),
                                                                    ('2024-12-29 12:00:00', '2024-12-29 13:00:00', FALSE),
                                                                    ('2024-12-29 13:00:00', '2024-12-29 14:00:00', FALSE),
                                                                    ('2024-12-29 14:00:00', '2024-12-29 15:00:00', FALSE),
                                                                    ('2024-12-29 15:00:00', '2024-12-29 16:00:00', FALSE),
                                                                    ('2024-12-29 16:00:00', '2024-12-29 17:00:00', FALSE),
                                                                    ('2024-12-30 09:00:00', '2024-12-30 10:00:00', FALSE),
                                                                    ('2024-12-30 10:00:00', '2024-12-30 11:00:00', FALSE);

-- Users table
CREATE TABLE users (
                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                       username VARCHAR(255) NOT NULL UNIQUE,
                       email VARCHAR(255) NOT NULL UNIQUE,
                       password VARCHAR(255) NOT NULL,
                       created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- Sample users
INSERT INTO users (username, email, password) VALUES
                                                  ('user1', 'johndoe@example.com', 'hashed_password_123'),
                                                  ('user2', 'janedoe@example.com', 'hashed_password_456'),
                                                  ('user3', 'user123@example.com', 'hashed_password_789');

-- Reservations table
CREATE TABLE reservations (
                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                       user_id BIGINT NOT NULL,
                       slot_id BIGINT NOT NULL UNIQUE,
                       FOREIGN KEY (user_id) REFERENCES users(id),
                       FOREIGN KEY (slot_id) REFERENCES available_slots(id)
);