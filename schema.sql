

CREATE DATABASE IF NOT EXISTS blood_donor_db;
USE blood_donor_db;

CREATE TABLE IF NOT EXISTS donors (
    donor_id        INT AUTO_INCREMENT PRIMARY KEY,
    full_name       VARCHAR(100) NOT NULL,
    blood_group     VARCHAR(5)   NOT NULL,
    city            VARCHAR(80)  NOT NULL,
    phone           VARCHAR(20)  NOT NULL,
    email           VARCHAR(100),
    gender          ENUM('Male','Female','Other') NOT NULL,
    date_of_birth   DATE         NOT NULL,
    is_available    BOOLEAN      DEFAULT TRUE,
    is_suspended    BOOLEAN      DEFAULT FALSE,
    registered_date DATETIME     DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS donation_history (
    donation_id    INT AUTO_INCREMENT PRIMARY KEY,
    donor_id       INT          NOT NULL,
    donation_date  DATE         NOT NULL,
    recipient_name VARCHAR(100),
    hospital_name  VARCHAR(150),
    city           VARCHAR(80),
    units_donated  INT          DEFAULT 1,
    CONSTRAINT fk_donor
        FOREIGN KEY (donor_id) REFERENCES donors(donor_id)
        ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE IF NOT EXISTS blood_requests (
    request_id          INT AUTO_INCREMENT PRIMARY KEY,
    requester_name      VARCHAR(100) NOT NULL,
    blood_group_needed  VARCHAR(5)   NOT NULL,
    city                VARCHAR(80)  NOT NULL,
    contact_no          VARCHAR(20)  NOT NULL,
    urgency_level       ENUM('Low','Medium','High','Critical') DEFAULT 'Medium',
    request_date        DATETIME     DEFAULT CURRENT_TIMESTAMP,
    is_fulfilled        BOOLEAN      DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS admin (
    admin_id      INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(64)  NOT NULL,
    full_name     VARCHAR(100) NOT NULL,
    created_at    DATETIME     DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_blood_city    ON donors(blood_group, city);
CREATE INDEX idx_availability  ON donors(is_available, is_suspended);
CREATE INDEX idx_donation_date ON donation_history(donor_id, donation_date);

-- ─────────────────────────────────────────────
--  DEFAULT ADMIN  (password: admin123)
--  SHA-256("admin123") hex
-- ─────────────────────────────────────────────
INSERT INTO admin (username, password_hash, full_name)
VALUES ('admin',
        '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9',
        'System Administrator')
ON DUPLICATE KEY UPDATE admin_id = admin_id;

INSERT INTO donors (full_name, blood_group, city, phone, email, gender, date_of_birth)
VALUES
  ('Ahmed Khan',     'A+',  'Karachi',   '0300-1234567', 'ahmed@mail.com',  'Male',   '1995-03-15'),
  ('Sara Malik',     'B+',  'Lahore',    '0311-9876543', 'sara@mail.com',   'Female', '1998-07-22'),
  ('Usman Ali',      'O+',  'Islamabad', '0321-5556677', 'usman@mail.com',  'Male',   '1992-11-05'),
  ('Fatima Zahra',   'AB+', 'Karachi',   '0333-4445566', 'fatima@mail.com', 'Female', '2000-01-30'),
  ('Bilal Siddiqui', 'A-',  'Quetta',    '0345-7778899', 'bilal@mail.com',  'Male',   '1990-06-18'),
  ('Zainab Hussain', 'B-',  'Peshawar',  '0312-3334455', 'zainab@mail.com', 'Female', '1997-09-12'),
  ('Adil Ali',       'O-',  'Sukkur',    '0301-2223344', 'adil@mail.com',   'Male',   '2003-05-20'),
  ('Ayesha Noor',    'AB-', 'Multan',    '0322-6667788', 'ayesha@mail.com', 'Female', '1996-12-25'),
  ('Hassan Raza',    'O+',  'Karachi',   '0334-8889900', 'hassan@mail.com', 'Male',   '1993-04-08'),
  ('Nadia Sheikh',   'A+',  'Lahore',    '0315-1112233', 'nadia@mail.com',  'Female', '1999-08-14');

--  SAMPLE DONATION HISTORY

INSERT INTO donation_history (donor_id, donation_date, recipient_name, hospital_name, city, units_donated)
VALUES
  (1, '2024-01-10', 'Ali Raza',   'Aga Khan Hospital', 'Karachi',   1),
  (3, '2024-02-14', 'Sana Begum', 'PIMS Hospital',     'Islamabad', 1),
  (7, '2025-12-01', 'Test Patient','Civil Hospital',    'Sukkur',    1);


INSERT INTO blood_requests (requester_name, blood_group_needed, city, contact_no, urgency_level)
VALUES
  ('Dr. Imran Baig', 'O+', 'Karachi',   '0300-0000001', 'Critical'),
  ('Hira Tariq',     'B+', 'Lahore',    '0311-0000002', 'High'),
  ('Asim Javed',     'A-', 'Islamabad', '0321-0000003', 'Medium');


DELIMITER //
CREATE PROCEDURE IF NOT EXISTS sp_search_donors(
    IN p_blood_group VARCHAR(5),
    IN p_city        VARCHAR(80)
)
BEGIN
    SELECT d.donor_id, d.full_name, d.blood_group, d.city,
           d.phone, d.gender, MAX(dh.donation_date) AS last_donation
    FROM donors d
    LEFT JOIN donation_history dh ON d.donor_id = dh.donor_id
    WHERE d.blood_group  = p_blood_group
      AND LOWER(d.city)  = LOWER(p_city)
      AND d.is_available = TRUE
      AND d.is_suspended = FALSE
    GROUP BY d.donor_id
    HAVING last_donation IS NULL
        OR last_donation < DATE_SUB(CURDATE(), INTERVAL 3 MONTH);
END //
DELIMITER ;
