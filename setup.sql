-- Airline Ticketing System Database Setup
-- Run this file in MySQL to create and populate the database

CREATE DATABASE IF NOT EXISTS airline_db;
USE airline_db;

CREATE TABLE IF NOT EXISTS flights (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    flight_no   VARCHAR(10) NOT NULL,
    origin      VARCHAR(50) NOT NULL,
    destination VARCHAR(50) NOT NULL,
    departure   DATETIME    NOT NULL,
    seats       INT         NOT NULL DEFAULT 50,
    price       DECIMAL(8,2) NOT NULL
);

CREATE TABLE IF NOT EXISTS bookings (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    flight_id   INT         NOT NULL,
    passenger   VARCHAR(100) NOT NULL,
    seat_no     VARCHAR(5)  NOT NULL,
    booked_at   TIMESTAMP   DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (flight_id) REFERENCES flights(id)
);

-- Sample flights
INSERT INTO flights (flight_no, origin, destination, departure, seats, price) VALUES
  ('AIR-001', 'Manila',    'Cebu',      '2026-06-10 08:00:00', 50, 1500.00),
  ('AIR-002', 'Manila',    'Singapore', '2026-06-11 10:30:00', 30, 6800.00),
  ('AIR-003', 'Cebu',      'Tokyo',     '2026-06-12 14:00:00', 40, 12500.00),
  ('AIR-004', 'Manila',    'Hong Kong', '2026-06-13 07:15:00', 35, 5200.00);

SELECT 'Database setup complete!' AS status;
