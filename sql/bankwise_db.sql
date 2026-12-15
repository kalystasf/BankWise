-- ============================================================================
-- Skema Database MySQL / MariaDB untuk Aplikasi BankWise
-- Database : bankwise_db
-- Target   : XAMPP MySQL / MariaDB & Apache Tomcat 8.5
-- ============================================================================

CREATE DATABASE IF NOT EXISTS bankwise_db
    CHARACTER SET utf8mb4;

USE bankwise_db;

-- ----------------------------------------------------------------------------
-- 1. Tabel users (Menyimpan Admin dan MarketingStaff)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    user_id       VARCHAR(20)  NOT NULL,
    username      VARCHAR(50)  NOT NULL,
    password      VARCHAR(255) NOT NULL,
    nama_lengkap  VARCHAR(100) NOT NULL,
    role          ENUM('ADMIN', 'MARKETING_STAFF') NOT NULL,
    divisi        VARCHAR(50)  DEFAULT NULL,
    PRIMARY KEY (user_id),
    UNIQUE KEY username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------------------------------------------------------
-- 2. Tabel customers (Menyimpan data nasabah dari Bank Marketing Dataset)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS customers (
    customer_id        VARCHAR(20) NOT NULL,
    age                INT         NOT NULL,
    job                VARCHAR(50) DEFAULT NULL,
    marital            VARCHAR(20) DEFAULT NULL,
    education          VARCHAR(50) DEFAULT NULL,
    has_credit_default TINYINT(1)  DEFAULT 0,
    balance            DOUBLE      DEFAULT 0,
    has_housing_loan   TINYINT(1)  DEFAULT 0,
    has_personal_loan  TINYINT(1)  DEFAULT 0,
    contact_type       VARCHAR(30) DEFAULT NULL,
    campaign_contacts  INT         DEFAULT 0,
    pdays              INT         DEFAULT -1,
    previous_contacts  INT         DEFAULT 0,
    previous_outcome   VARCHAR(30) DEFAULT NULL,
    subscribed         TINYINT(1)  DEFAULT 0,
    PRIMARY KEY (customer_id),
    INDEX idx_customers_job (job),
    INDEX idx_customers_age (age)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------------------------------------------------------
-- 3. Tabel campaigns (Asosiasi 1..* dengan MarketingStaff pada tabel users)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS campaigns (
    campaign_id     VARCHAR(20)  NOT NULL,
    nama_campaign   VARCHAR(100) NOT NULL,
    tanggal_mulai   DATE         NOT NULL,
    tanggal_selesai DATE         NOT NULL,
    status          VARCHAR(30)  DEFAULT 'DRAFT',
    created_by      VARCHAR(20)  NOT NULL,
    PRIMARY KEY (campaign_id),
    KEY created_by (created_by),
    CONSTRAINT campaigns_ibfk_1
        FOREIGN KEY (created_by) REFERENCES users (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------------------------------------------------------
-- 4. Tabel campaign_targets (Relasi Agregasi Campaign <-> Customer)
--    Jika kampanye dihapus, relasi target terhapus namun data Customer tetap ada.
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS campaign_targets (
    campaign_id VARCHAR(20) NOT NULL,
    customer_id VARCHAR(20) NOT NULL,
    PRIMARY KEY (campaign_id, customer_id),
    KEY customer_id (customer_id),
    CONSTRAINT campaign_targets_ibfk_1
        FOREIGN KEY (campaign_id) REFERENCES campaigns (campaign_id)
        ON DELETE CASCADE,
    CONSTRAINT campaign_targets_ibfk_2
        FOREIGN KEY (customer_id) REFERENCES customers (customer_id)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------------------------------------------------------
-- 5. Tabel prediction_records (Relasi Komposisi dengan Campaign)
--    Jika kampanye dihapus, seluruh PredictionRecord miliknya ikut terhapus.
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS prediction_records (
    record_id           VARCHAR(20) NOT NULL,
    campaign_id         VARCHAR(20) NOT NULL,
    customer_id         VARCHAR(20) NOT NULL,
    probability         DOUBLE      NOT NULL,
    predicted_subscribe TINYINT(1)  NOT NULL,
    model_name          VARCHAR(50) NOT NULL,
    predicted_at        DATETIME    DEFAULT CURRENT_TIMESTAMP,
    actual_outcome      TINYINT(1)  DEFAULT NULL,
    PRIMARY KEY (record_id),
    KEY campaign_id (campaign_id),
    KEY customer_id (customer_id),
    CONSTRAINT prediction_records_ibfk_1
        FOREIGN KEY (campaign_id) REFERENCES campaigns (campaign_id)
        ON DELETE CASCADE,
    CONSTRAINT prediction_records_ibfk_2
        FOREIGN KEY (customer_id) REFERENCES customers (customer_id)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------------------------------------------------------
-- 6. Tabel customer_segments & segment_members (Relasi Komposisi dengan Campaign)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS customer_segments (
    segment_id      INT         NOT NULL AUTO_INCREMENT,
    campaign_id     VARCHAR(20) NOT NULL,
    segment_name    VARCHAR(50) NOT NULL,
    min_probability DOUBLE      NOT NULL,
    max_probability DOUBLE      NOT NULL,
    PRIMARY KEY (segment_id),
    UNIQUE KEY uk_segment_campaign_name (campaign_id, segment_name),
    CONSTRAINT customer_segments_ibfk_1
        FOREIGN KEY (campaign_id) REFERENCES campaigns (campaign_id)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS segment_members (
    segment_id  INT         NOT NULL,
    customer_id VARCHAR(20) NOT NULL,
    PRIMARY KEY (segment_id, customer_id),
    KEY customer_id (customer_id),
    CONSTRAINT segment_members_ibfk_1
        FOREIGN KEY (segment_id) REFERENCES customer_segments (segment_id)
        ON DELETE CASCADE,
    CONSTRAINT segment_members_ibfk_2
        FOREIGN KEY (customer_id) REFERENCES customers (customer_id)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------------------------------------------------------
-- Data Awal (Seed) Pengguna untuk Pengujian Login Sesuai Role
-- ----------------------------------------------------------------------------
INSERT INTO users (user_id, username, password, nama_lengkap, role, divisi)
VALUES
    ('ADM-001', 'admin', 'admin123', 'Administrator BankWise', 'ADMIN', NULL),
    ('STF-001', 'marketing', 'staff123', 'Sari Dewi', 'MARKETING_STAFF', 'Retail & Deposito')
ON DUPLICATE KEY UPDATE
    nama_lengkap = VALUES(nama_lengkap),
    role         = VALUES(role),
    divisi       = VALUES(divisi);
