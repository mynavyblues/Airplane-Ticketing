-- Run this once in MySQL before launching the app.
CREATE DATABASE IF NOT EXISTS airline_db;
USE airline_db;

CREATE TABLE IF NOT EXISTS users (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(64)  NOT NULL,
    role        VARCHAR(20)  NOT NULL DEFAULT 'client',
    full_name   VARCHAR(100),
    birthdate   DATE,
    gender      VARCHAR(20),
    address     VARCHAR(255),
    email       VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS flights (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    flight_no   VARCHAR(20)   NOT NULL,
    origin      VARCHAR(50)   NOT NULL,
    destination VARCHAR(50)   NOT NULL,
    departure   DATETIME      NOT NULL,
    seats       INT           NOT NULL DEFAULT 50,
    price       DECIMAL(10,2) NOT NULL
);

CREATE TABLE IF NOT EXISTS bookings (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    flight_id      INT          NOT NULL,
    user_id        INT          NOT NULL,
    passenger_name VARCHAR(100) NOT NULL,
    seat_no        VARCHAR(5)   NOT NULL,
    -- 'pending_payment'    = client submitted, awaiting admin payment confirmation
    -- 'confirmed'          = live booking, payment verified
    -- 'reschedule_pending' = client requested a schedule change, awaiting admin approval
    -- 'cancelled'          = cancelled by client or admin
    status                       VARCHAR(20)  NOT NULL DEFAULT 'pending_payment',
    -- Reschedule request fields (NULL when no request is pending)
    reschedule_flight_id         INT          DEFAULT NULL,
    reschedule_seat_no           VARCHAR(5)   DEFAULT NULL,
    booked_at                    TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (flight_id)          REFERENCES flights(id),
    FOREIGN KEY (user_id)            REFERENCES users(id),
    FOREIGN KEY (reschedule_flight_id) REFERENCES flights(id)
);

CREATE TABLE IF NOT EXISTS payments (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    booking_id   INT           NOT NULL,
    amount       DECIMAL(10,2) NOT NULL,
    method       VARCHAR(50)   NOT NULL,
    reference_no VARCHAR(100),
    -- 'pending'  = submitted by client, not yet verified
    -- 'paid'     = confirmed by admin
    -- 'refunded' = cancelled booking
    status       VARCHAR(20)   NOT NULL DEFAULT 'pending',
    paid_at      TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (booking_id) REFERENCES bookings(id)
);

-- Default admin account (password: admin123)
INSERT IGNORE INTO users (username, password, role, full_name, email)
VALUES (
    'admin',
    '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9',
    'admin', 'System Administrator', 'admin@airline.com'
);

-- Sample flights
INSERT IGNORE INTO flights (id, flight_no, origin, destination, departure, seats, price) VALUES
  (1, 'AIR-001', 'Manila',    'Cebu',      '2026-06-10 08:00:00', 50, 1500.00),
  (2, 'AIR-002', 'Manila',    'Singapore', '2026-06-11 10:30:00', 30, 6800.00),
  (3, 'AIR-003', 'Cebu',      'Tokyo',     '2026-06-12 14:00:00', 40, 12500.00),
  (4, 'AIR-004', 'Manila',    'Hong Kong', '2026-06-13 07:15:00', 35, 5200.00);