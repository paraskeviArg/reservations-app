CREATE TABLE users (
                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                       username VARCHAR(255) NOT NULL UNIQUE,
                       email VARCHAR(255) NOT NULL UNIQUE,
                       password VARCHAR(255) NOT NULL
);

CREATE TABLE available_slots (
                      id BIGINT AUTO_INCREMENT PRIMARY KEY,
                      start_time TIMESTAMP NOT NULL,
                      end_time TIMESTAMP NOT NULL,
                      is_reserved BOOLEAN NOT NULL
);

CREATE TABLE reservations (
                             id BIGINT AUTO_INCREMENT PRIMARY KEY,
                             user_id BIGINT NOT NULL,
                             slot_id BIGINT NOT NULL UNIQUE,
                             CONSTRAINT fk_user FOREIGN KEY (user_id) REFERENCES users(id),
                             CONSTRAINT fk_slot FOREIGN KEY (slot_id) REFERENCES available_slots(id)
);
