-- Hotel Reservation System - Supabase (PostgreSQL) schema + sample data
-- Run in Supabase Dashboard > SQL Editor > New query > paste this file > Run.
-- WARNING: re-running drops and recreates the tables (all data is reset).

DROP TABLE IF EXISTS bookings CASCADE;
DROP TABLE IF EXISTS rooms CASCADE;
DROP TABLE IF EXISTS guests CASCADE;
DROP TABLE IF EXISTS staff CASCADE;

CREATE TABLE staff (
    id            SERIAL PRIMARY KEY,
    full_name     VARCHAR(100) NOT NULL,
    phone         VARCHAR(20),
    email         VARCHAR(100),
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash CHAR(64)     NOT NULL,          -- SHA-256 hex
    role          VARCHAR(30)  NOT NULL DEFAULT 'Receptionist'
);

CREATE TABLE guests (
    id          SERIAL PRIMARY KEY,
    full_name   VARCHAR(100) NOT NULL,
    phone       VARCHAR(20)  NOT NULL,
    email       VARCHAR(100),
    id_number   VARCHAR(50)  NOT NULL,
    nationality VARCHAR(50),
    gender      VARCHAR(10),
    created_at  TIMESTAMPTZ DEFAULT now()
);

CREATE TABLE rooms (
    id          SERIAL PRIMARY KEY,
    room_number VARCHAR(10)   NOT NULL UNIQUE,
    room_type   VARCHAR(20)   NOT NULL,
    price       NUMERIC(10,2) NOT NULL CHECK (price > 0),
    status      VARCHAR(20)   NOT NULL DEFAULT 'AVAILABLE'
                CHECK (status IN ('AVAILABLE','OCCUPIED','MAINTENANCE')),
    has_wifi    BOOLEAN NOT NULL DEFAULT TRUE,
    has_ac      BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE bookings (
    id             SERIAL PRIMARY KEY,
    guest_id       INT NOT NULL REFERENCES guests(id) ON DELETE RESTRICT,
    room_id        INT NOT NULL REFERENCES rooms(id)  ON DELETE RESTRICT,
    check_in       DATE NOT NULL,
    check_out      DATE NOT NULL,
    total          NUMERIC(10,2) NOT NULL,
    payment_method VARCHAR(20) NOT NULL,
    status         VARCHAR(20) NOT NULL DEFAULT 'BOOKED'
                   CHECK (status IN ('BOOKED','CHECKED_IN','CHECKED_OUT','CANCELLED')),
    breakfast      BOOLEAN NOT NULL DEFAULT FALSE,
    created_at     TIMESTAMPTZ DEFAULT now(),
    CONSTRAINT chk_dates CHECK (check_out > check_in)
);

-- Security: block Supabase's public REST API from reading these tables.
-- The desktop app connects directly as the database owner, so it is not affected.
ALTER TABLE staff    ENABLE ROW LEVEL SECURITY;
ALTER TABLE guests   ENABLE ROW LEVEL SECURITY;
ALTER TABLE rooms    ENABLE ROW LEVEL SECURITY;
ALTER TABLE bookings ENABLE ROW LEVEL SECURITY;

-- Default logins:  admin / admin123   and   reception / desk123
INSERT INTO staff (full_name, phone, email, username, password_hash, role) VALUES
('System Administrator', '+232 76 000000', 'admin@hotel.sl', 'admin', encode(sha256('admin123'::bytea), 'hex'), 'Manager'),
('Front Desk', '+232 77 111111', 'desk@hotel.sl', 'reception', encode(sha256('desk123'::bytea), 'hex'), 'Receptionist');

INSERT INTO rooms (room_number, room_type, price, status, has_wifi, has_ac) VALUES
('101', 'Single', 250.00,  'AVAILABLE',   TRUE,  FALSE),  -- 1
('102', 'Single', 250.00,  'OCCUPIED',    TRUE,  TRUE),   -- 2
('103', 'Single', 280.00,  'AVAILABLE',   TRUE,  TRUE),   -- 3
('201', 'Double', 400.00,  'OCCUPIED',    TRUE,  TRUE),   -- 4
('202', 'Double', 400.00,  'MAINTENANCE', TRUE,  TRUE),   -- 5
('203', 'Double', 420.00,  'AVAILABLE',   TRUE,  TRUE),   -- 6
('301', 'Suite',  750.00,  'OCCUPIED',    TRUE,  TRUE),   -- 7
('302', 'Suite',  750.00,  'AVAILABLE',   TRUE,  TRUE),   -- 8
('401', 'Deluxe', 1000.00, 'AVAILABLE',   TRUE,  TRUE),   -- 9
('402', 'Deluxe', 1100.00, 'AVAILABLE',   TRUE,  TRUE);   -- 10

INSERT INTO guests (full_name, phone, email, id_number, nationality, gender) VALUES
('Aminata Kamara',   '+232 76 123456', 'aminata@example.com',  'SL-0012345', 'Sierra Leonean', 'Female'),  -- 1
('Mohamed Bangura',  '+232 77 654321', 'mbangura@example.com', 'SL-0098765', 'Sierra Leonean', 'Male'),    -- 2
('Grace Johnson',    '+231 88 555123', 'grace.j@example.com',  'LR-445566',  'Liberian',       'Female'),  -- 3
('Ibrahim Sesay',    '+232 78 220011', 'isesay@example.com',   'SL-0044321', 'Sierra Leonean', 'Male'),    -- 4
('Fatmata Conteh',   '+232 79 330022', 'fconteh@example.com',  'SL-0077110', 'Sierra Leonean', 'Female'),  -- 5
('Kwame Mensah',     '+233 24 555777', 'kwame.m@example.com',  'GH-889900',  'Ghanaian',       'Male'),    -- 6
('Mariama Diallo',   '+224 62 111222', 'mdiallo@example.com',  'GN-332211',  'Guinean',        'Female'),  -- 7
('James Thompson',   '+44 7700 900123','jthompson@example.com','UK-5566778', 'British',        'Male');    -- 8

INSERT INTO bookings (guest_id, room_id, check_in, check_out, total, payment_method, status, breakfast, created_at) VALUES
(2, 7, CURRENT_DATE - 9, CURRENT_DATE - 6, 2250.00, 'Card',         'CHECKED_OUT', FALSE, now() - interval '10 days'),
(6, 9, CURRENT_DATE - 8, CURRENT_DATE - 4, 4200.00, 'Card',         'CHECKED_OUT', TRUE,  now() - interval '9 days'),
(3, 4, CURRENT_DATE - 6, CURRENT_DATE - 3, 1200.00, 'Mobile Money', 'CHECKED_OUT', FALSE, now() - interval '7 days'),
(7, 6, CURRENT_DATE - 2, CURRENT_DATE + 1, 1260.00, 'Cash',         'CANCELLED',   FALSE, now() - interval '5 days'),
(4, 2, CURRENT_DATE - 1, CURRENT_DATE + 2, 900.00,  'Mobile Money', 'CHECKED_IN',  TRUE,  now() - interval '3 days'),
(8, 7, CURRENT_DATE - 1, CURRENT_DATE + 4, 4000.00, 'Card',         'CHECKED_IN',  TRUE,  now() - interval '2 days'),
(1, 4, CURRENT_DATE,     CURRENT_DATE + 3, 1350.00, 'Mobile Money', 'CHECKED_IN',  TRUE,  now() - interval '1 day'),
(5, 8, CURRENT_DATE + 1, CURRENT_DATE + 3, 1500.00, 'Cash',         'BOOKED',      FALSE, now() - interval '12 hours'),
(6, 10, CURRENT_DATE + 3, CURRENT_DATE + 6, 3450.00,'Card',         'BOOKED',      TRUE,  now() - interval '2 hours');
