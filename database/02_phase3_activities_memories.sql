-- ============================================================
-- RememberMe Phase 3 Schema Reference (MySQL 8.0, utf8mb4)
-- Hibernate ddl-auto=update creates these automatically on startup.
-- ============================================================

USE rememberme;

CREATE TABLE IF NOT EXISTS daily_activities (
  id BIGINT NOT NULL AUTO_INCREMENT,
  patient_id BIGINT NOT NULL,
  title VARCHAR(120) NOT NULL,
  scheduled_time VARCHAR(5) NOT NULL,
  icon VARCHAR(40) NOT NULL DEFAULT 'calendar',
  completed BIT(1) NOT NULL DEFAULT b'0',
  completed_at DATETIME(6) DEFAULT NULL,
  notes VARCHAR(255) DEFAULT NULL,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  KEY idx_activities_patient_time (patient_id, scheduled_time),
  CONSTRAINT fk_activities_patient FOREIGN KEY (patient_id) REFERENCES patients (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS patient_memories (
  id BIGINT NOT NULL AUTO_INCREMENT,
  patient_id BIGINT NOT NULL,
  category VARCHAR(20) NOT NULL,
  title VARCHAR(120) NOT NULL,
  subtitle VARCHAR(160) DEFAULT NULL,
  story TEXT,
  emoji VARCHAR(16) NOT NULL DEFAULT '❤️',
  photo_url VARCHAR(500) DEFAULT NULL,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  KEY idx_memories_patient_category (patient_id, category),
  CONSTRAINT fk_memories_patient FOREIGN KEY (patient_id) REFERENCES patients (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
