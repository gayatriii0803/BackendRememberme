-- ============================================================
-- RememberMe Phase 2 Schema Reference (MySQL 8.0, utf8mb4)
-- Hibernate ddl-auto=update creates these automatically on startup.
-- Keep this script to study or recreate the schema in MySQL Workbench.
-- ============================================================

USE rememberme;

CREATE TABLE IF NOT EXISTS users (
  id BIGINT NOT NULL AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL,
  email VARCHAR(120) NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  role VARCHAR(20) NOT NULL,
  preferred_language VARCHAR(10) NOT NULL DEFAULT 'en',
  active BIT(1) NOT NULL DEFAULT b'1',
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_users_username (username),
  UNIQUE KEY uk_users_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS patients (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  full_name VARCHAR(100) NOT NULL,
  age INT NOT NULL,
  blood_group VARCHAR(10) DEFAULT NULL,
  emergency_contact VARCHAR(150) DEFAULT NULL,
  notes TEXT,
  photo_url VARCHAR(500) DEFAULT NULL,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_patients_user (user_id),
  CONSTRAINT fk_patients_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS caregivers (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  full_name VARCHAR(100) NOT NULL,
  age INT DEFAULT NULL,
  phone VARCHAR(30) DEFAULT NULL,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_caregivers_user (user_id),
  CONSTRAINT fk_caregivers_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS caregiver_patients (
  id BIGINT NOT NULL AUTO_INCREMENT,
  caregiver_id BIGINT NOT NULL,
  patient_id BIGINT NOT NULL,
  relationship VARCHAR(60) NOT NULL DEFAULT 'Caregiver',
  primary_caregiver BIT(1) NOT NULL DEFAULT b'0',
  created_at DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_caregiver_patient (caregiver_id, patient_id),
  CONSTRAINT fk_cp_caregiver FOREIGN KEY (caregiver_id) REFERENCES caregivers (id) ON DELETE CASCADE,
  CONSTRAINT fk_cp_patient FOREIGN KEY (patient_id) REFERENCES patients (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
