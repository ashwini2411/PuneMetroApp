CREATE DATABASE IF NOT EXISTS punemetro;
USE punemetro;

CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'user'
);

CREATE TABLE IF NOT EXISTS medical_claims (
    id VARCHAR(20) PRIMARY KEY,
    passenger_name VARCHAR(100) NOT NULL,
    ticket_details VARCHAR(100),
    incident_date VARCHAR(20) NOT NULL,
    hospital_name VARCHAR(100) NOT NULL,
    doctor_name VARCHAR(100) NOT NULL,
    claim_amount INT NOT NULL,
    document_name VARCHAR(255) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'UNDER REVIEW'
);

-- ============================================================
-- One Pune Card Applications Table (NEW)
-- ============================================================
CREATE TABLE IF NOT EXISTS one_pune_card_applications (
    id VARCHAR(20) PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    dob VARCHAR(20) NOT NULL,
    gender VARCHAR(10) NOT NULL,
    mobile VARCHAR(15) NOT NULL,
    email VARCHAR(100),
    address_line1 VARCHAR(150) NOT NULL,
    address_line2 VARCHAR(150),
    city VARCHAR(60) NOT NULL,
    pincode VARCHAR(10) NOT NULL,
    kyc_type VARCHAR(10) NOT NULL DEFAULT 'LIMITED',
    id_type VARCHAR(30) NOT NULL,
    id_number VARCHAR(50) NOT NULL,
    pan_number VARCHAR(20),
    card_type VARCHAR(30) NOT NULL DEFAULT 'STANDARD',
    student_id_number VARCHAR(50),
    institution_name VARCHAR(150),
    guardian_name VARCHAR(100),
    guardian_mobile VARCHAR(15),
    guardian_relation VARCHAR(30),
    initial_load_amount INT NOT NULL DEFAULT 100,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    ucrn VARCHAR(20),
    applied_on TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Insert default admin and user
INSERT IGNORE INTO users (username, password, role) VALUES ('admin', 'admin123', 'admin');
INSERT IGNORE INTO users (username, password, role) VALUES ('user', 'pass', 'user');