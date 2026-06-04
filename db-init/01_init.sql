-- 1. users
CREATE TABLE IF NOT EXISTS users (
                                     id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                     public_id CHAR(36) NOT NULL UNIQUE,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NULL,
    auth_provider ENUM('LOCAL', 'GOOGLE') NOT NULL,
    google_id VARCHAR(255) NULL UNIQUE,
    email_verified BOOLEAN NOT NULL DEFAULT FALSE,
    preferred_language VARCHAR(10) NOT NULL DEFAULT 'en',
    status ENUM('ACTIVE', 'BLOCKED', 'PENDING_EMAIL_VERIFICATION', 'DELETED') NOT NULL DEFAULT 'ACTIVE',
    token_version INT NOT NULL DEFAULT 0,
    last_login_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME NULL,
    INDEX idx_users_status (status)
    ) ENGINE=InnoDB;

-- 2. businesses
CREATE TABLE IF NOT EXISTS businesses (
                                          id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                          public_id CHAR(36) NOT NULL UNIQUE,
    name VARCHAR(150) NOT NULL,
    created_by_user_id BIGINT NULL,
    current_plan ENUM('FREE', 'PRO', 'BUSINESS') NOT NULL DEFAULT 'FREE',
    status ENUM('ACTIVE', 'BLOCKED', 'SUSPENDED', 'DELETED') NOT NULL DEFAULT 'ACTIVE',
    default_currency VARCHAR(10) NULL,
    default_timezone VARCHAR(100) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME NULL,
    FOREIGN KEY (created_by_user_id) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_businesses_status (status)
    ) ENGINE=InnoDB;

-- 3. business_members
CREATE TABLE IF NOT EXISTS business_members (
                                                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                                public_id CHAR(36) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    business_id BIGINT NOT NULL,
    role ENUM('OWNER', 'ADMIN', 'EMPLOYEE') NOT NULL DEFAULT 'OWNER',
    status ENUM('ACTIVE', 'INVITED', 'BLOCKED', 'DELETED') NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME NULL,
    UNIQUE KEY uk_business_members_user_business (user_id, business_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (business_id) REFERENCES businesses(id) ON DELETE CASCADE,
    INDEX idx_business_members_status (status)
    ) ENGINE=InnoDB;

-- 4. business_settings
CREATE TABLE IF NOT EXISTS business_settings (
                                                 id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                                 business_id BIGINT NOT NULL UNIQUE,
                                                 language VARCHAR(10) NOT NULL DEFAULT 'en',
    ticket_footer_text VARCHAR(255) NULL,
    show_powered_by_quickpos BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (business_id) REFERENCES businesses(id) ON DELETE CASCADE
    ) ENGINE=InnoDB;

-- 5. woocommerce_stores
CREATE TABLE IF NOT EXISTS woocommerce_stores (
                                                  id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                                  public_id CHAR(36) NOT NULL UNIQUE,
    business_id BIGINT NOT NULL,
    store_url VARCHAR(500) NOT NULL,
    normalized_store_url VARCHAR(500) NOT NULL,
    store_name VARCHAR(255) NULL,
    store_currency VARCHAR(10) NULL,
    store_timezone VARCHAR(100) NULL,
    woocommerce_version VARCHAR(50) NULL,
    wordpress_version VARCHAR(50) NULL,
    consumer_key_encrypted TEXT NULL,
    consumer_secret_encrypted TEXT NULL,
    encryption_version VARCHAR(30) NOT NULL DEFAULT 'AES_GCM_V1',
    key_version VARCHAR(30) NOT NULL DEFAULT 'V1',
    connection_status ENUM('PENDING_TEST', 'CONNECTED', 'INVALID_CREDENTIALS', 'CONNECTION_ERROR', 'DISCONNECTED') NOT NULL DEFAULT 'PENDING_TEST',
    connected_at DATETIME NULL,
    disconnected_at DATETIME NULL,
    last_successful_connection_at DATETIME NULL,
    last_failed_connection_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME NULL,
    UNIQUE KEY uk_woocommerce_stores_business_url (business_id, normalized_store_url),
    FOREIGN KEY (business_id) REFERENCES businesses(id) ON DELETE CASCADE,
    INDEX idx_woocommerce_stores_connection_status (connection_status)
    ) ENGINE=InnoDB;

-- 6. order_attempt_logs
CREATE TABLE IF NOT EXISTS order_attempt_logs (
                                                  id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                                  public_id CHAR(36) NOT NULL UNIQUE,
    business_id BIGINT NOT NULL,
    store_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    idempotency_key VARCHAR(150) NULL UNIQUE,
    status ENUM('STARTED', 'SUCCESS', 'FAILED', 'REJECTED_BY_WOOCOMMERCE', 'CONNECTION_ERROR') NOT NULL,
    payment_method ENUM('CASH', 'CARD', 'TRANSFER', 'OTHER') NOT NULL,
    payment_note VARCHAR(255) NULL,
    item_count INT NOT NULL,
    total_amount DECIMAL(12,2) NULL,
    currency VARCHAR(10) NULL,
    woocommerce_order_id BIGINT NULL,
    woocommerce_order_number VARCHAR(100) NULL,
    error_code VARCHAR(100) NULL,
    error_message VARCHAR(500) NULL,
    ip_address VARCHAR(100) NULL,
    user_agent VARCHAR(500) NULL,
    device_id VARCHAR(100) NULL,
    device_info VARCHAR(500) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (business_id) REFERENCES businesses(id) ON DELETE CASCADE,
    FOREIGN KEY (store_id) REFERENCES woocommerce_stores(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_order_attempt_logs_status (status),
    INDEX idx_order_attempt_logs_woocommerce_order_id (woocommerce_order_id)
    ) ENGINE=InnoDB;

-- 7. technical_logs
CREATE TABLE IF NOT EXISTS technical_logs (
                                              id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                              public_id CHAR(36) NOT NULL UNIQUE,
    business_id BIGINT NULL,
    store_id BIGINT NULL,
    user_id BIGINT NULL,
    level ENUM('INFO', 'WARNING', 'ERROR', 'SECURITY') NOT NULL,
    event_type VARCHAR(100) NOT NULL,
    message VARCHAR(500) NOT NULL,
    error_code VARCHAR(100) NULL,
    safe_metadata_json JSON NULL,
    ip_address VARCHAR(100) NULL,
    user_agent VARCHAR(500) NULL,
    device_id VARCHAR(100) NULL,
    device_info VARCHAR(500) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (business_id) REFERENCES businesses(id) ON DELETE CASCADE,
    FOREIGN KEY (store_id) REFERENCES woocommerce_stores(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_technical_logs_event_type (event_type)
    ) ENGINE=InnoDB;

-- 8. audit_logs
CREATE TABLE IF NOT EXISTS audit_logs (
                                          id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                          public_id CHAR(36) NOT NULL UNIQUE,
    business_id BIGINT NULL,
    user_id BIGINT NULL,
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(100) NULL,
    entity_id BIGINT NULL,
    safe_metadata_json JSON NULL,
    ip_address VARCHAR(100) NULL,
    user_agent VARCHAR(500) NULL,
    device_id VARCHAR(100) NULL,
    device_info VARCHAR(500) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (business_id) REFERENCES businesses(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_audit_logs_action (action),
    INDEX idx_audit_logs_entity (entity_type, entity_id)
    ) ENGINE=InnoDB;

-- 9. user_sessions
CREATE TABLE IF NOT EXISTS user_sessions (
                                             id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                             public_id CHAR(36) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    refresh_token_hash VARCHAR(255) NOT NULL,
    device_id VARCHAR(100) NULL,
    device_info VARCHAR(500) NULL,
    ip_address VARCHAR(100) NULL,
    user_agent VARCHAR(500) NULL,
    expires_at DATETIME NOT NULL,
    revoked_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_sessions_device_id (device_id),
    INDEX idx_user_sessions_expires_at (expires_at)
    ) ENGINE=InnoDB;