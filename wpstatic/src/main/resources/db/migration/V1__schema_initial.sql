CREATE TABLE user (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    first_name    VARCHAR(100) NOT NULL,
    last_name     VARCHAR(100) NOT NULL,
    email         VARCHAR(254) NOT NULL,
    password_hash VARCHAR(255) NULL,
    is_admin      BOOLEAN      NOT NULL DEFAULT FALSE,
    status        ENUM('PENDING', 'ACTIVE', 'DISABLED') NOT NULL DEFAULT 'PENDING',
    created_at    DATETIME(6)  NOT NULL,
    updated_at    DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_user_email UNIQUE (email)
);

CREATE TABLE schedule (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    name            VARCHAR(255) NOT NULL,
    cron_expression VARCHAR(100) NOT NULL,
    next_run_at     DATETIME(6)  NULL,
    is_active       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_by      BIGINT       NOT NULL,
    created_at      DATETIME(6)  NOT NULL,
    updated_at      DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_schedule_active_next_run (is_active, next_run_at),
    CONSTRAINT fk_schedule_created_by FOREIGN KEY (created_by) REFERENCES user (id)
);

CREATE TABLE site (
    id               BIGINT        NOT NULL AUTO_INCREMENT,
    name             VARCHAR(255)  NOT NULL,
    source_url       VARCHAR(2048) NOT NULL,
    public_url       VARCHAR(750)  COLLATE utf8mb4_bin NOT NULL,
    destination_path VARCHAR(750)  COLLATE utf8mb4_bin NOT NULL,
    schedule_id      BIGINT        NULL,
    is_active        BOOLEAN       NOT NULL DEFAULT TRUE,
    created_at       DATETIME(6)   NOT NULL,
    updated_at       DATETIME(6)   NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_site_public_url UNIQUE (public_url),
    CONSTRAINT uk_site_destination_path UNIQUE (destination_path),
    CONSTRAINT fk_site_schedule FOREIGN KEY (schedule_id) REFERENCES schedule (id)
);

CREATE TABLE export (
    id                BIGINT      NOT NULL AUTO_INCREMENT,
    site_id           BIGINT      NOT NULL,
    triggered_by      BIGINT      NULL,
    schedule_id       BIGINT      NULL,
    retry_of_id       BIGINT      NULL,
    trigger_type      ENUM('MANUAL', 'SCHEDULED', 'RETRY') NOT NULL,
    force_full_export BOOLEAN     NOT NULL,
    status            ENUM('PENDING', 'RUNNING', 'SUCCEEDED', 'FAILED', 'SKIPPED') NOT NULL DEFAULT 'PENDING',
    created_at        DATETIME(6) NOT NULL,
    started_at        DATETIME(6) NULL,
    finished_at       DATETIME(6) NULL,
    error_message     TEXT        NULL,
    PRIMARY KEY (id),
    INDEX idx_export_queue (status, created_at, id),
    INDEX idx_export_site_status (site_id, status),
    UNIQUE INDEX uk_export_site_pending ((CASE WHEN status = 'PENDING' THEN site_id END)),
    UNIQUE INDEX uk_export_site_running ((CASE WHEN status = 'RUNNING' THEN site_id END)),
    CONSTRAINT fk_export_site FOREIGN KEY (site_id) REFERENCES site (id),
    CONSTRAINT fk_export_triggered_by FOREIGN KEY (triggered_by) REFERENCES user (id),
    CONSTRAINT fk_export_schedule FOREIGN KEY (schedule_id) REFERENCES schedule (id),
    CONSTRAINT fk_export_retry_of FOREIGN KEY (retry_of_id) REFERENCES export (id)
);
CREATE TABLE site_resource (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    site_id      BIGINT       NOT NULL,
    resource_url VARCHAR(750) COLLATE utf8mb4_bin NOT NULL,
    content_hash CHAR(64)     NOT NULL,
    updated_at   DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_site_resource_url UNIQUE (site_id, resource_url),
    CONSTRAINT fk_site_resource_site FOREIGN KEY (site_id) REFERENCES site (id)
);

CREATE TABLE site_editor (
    user_id     BIGINT      NOT NULL,
    site_id     BIGINT      NOT NULL,
    assigned_by BIGINT      NOT NULL,
    assigned_at DATETIME(6) NOT NULL,
    PRIMARY KEY (user_id, site_id),
    CONSTRAINT fk_site_editor_user FOREIGN KEY (user_id) REFERENCES user (id),
    CONSTRAINT fk_site_editor_site FOREIGN KEY (site_id) REFERENCES site (id),
    CONSTRAINT fk_site_editor_assigned_by FOREIGN KEY (assigned_by) REFERENCES user (id)
);

CREATE TABLE user_token (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    user_id    BIGINT       NOT NULL,
    token_hash VARCHAR(255) NOT NULL,
    type       ENUM('ACCOUNT_ACTIVATION', 'PASSWORD_RESET') NOT NULL,
    created_at DATETIME(6)  NOT NULL,
    expires_at DATETIME(6)  NOT NULL,
    used_at    DATETIME(6)  NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_user_token_hash UNIQUE (token_hash),
    CONSTRAINT fk_user_token_user FOREIGN KEY (user_id) REFERENCES user (id)
);

CREATE TABLE notification (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    export_id  BIGINT      NOT NULL,
    type       ENUM('EXPORT_SUCCEEDED', 'EXPORT_FAILED', 'DYNAMIC_CONTENT_LOST') NOT NULL,
    message    TEXT        NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_notification_export FOREIGN KEY (export_id) REFERENCES export (id)
);

CREATE TABLE notification_recipient (
    notification_id BIGINT      NOT NULL,
    user_id         BIGINT      NOT NULL,
    read_at         DATETIME(6) NULL,
    email_sent_at   DATETIME(6) NULL,
    PRIMARY KEY (notification_id, user_id),
    CONSTRAINT fk_notification_recipient_notification FOREIGN KEY (notification_id) REFERENCES notification (id),
    CONSTRAINT fk_notification_recipient_user FOREIGN KEY (user_id) REFERENCES user (id)
);

CREATE TABLE export_requester (
    export_id    BIGINT      NOT NULL,
    user_id      BIGINT      NOT NULL,
    requested_at DATETIME(6) NOT NULL,
    PRIMARY KEY (export_id, user_id),
    CONSTRAINT fk_export_requester_export FOREIGN KEY (export_id) REFERENCES export (id),
    CONSTRAINT fk_export_requester_user FOREIGN KEY (user_id) REFERENCES user (id)
);

CREATE TABLE export_log (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    export_id  BIGINT      NOT NULL,
    level      ENUM('INFO', 'WARNING', 'ERROR') NOT NULL,
    step       VARCHAR(50) NOT NULL,
    message    TEXT        NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_export_log_export FOREIGN KEY (export_id) REFERENCES export (id)
);