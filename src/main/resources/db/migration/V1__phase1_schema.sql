-- Phase 1 schema (users, issues, timeline).
-- Teammates: Phase 3 migration is V3, Phase 4 is V4. Do not reuse numbers.

CREATE TABLE app_users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    created_at DATETIME(6) NOT NULL,
    email VARCHAR(254) NOT NULL,
    name VARCHAR(120) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role ENUM('ADMIN','CITIZEN','OFFICIAL','VERIFIER') NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_app_users_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE issues (
    issue_type VARCHAR(31) NOT NULL,
    id BIGINT NOT NULL AUTO_INCREMENT,
    created_at DATETIME(6) NOT NULL,
    description TEXT NOT NULL,
    district VARCHAR(100) NOT NULL,
    rejection_reason VARCHAR(1000) NULL,
    source_link VARCHAR(2048) NULL,
    status ENUM('IN_COURT','PENDING_APPROVAL','REJECTED','REPORTED','RESOLVED','STALLED','UNDER_INVESTIGATION') NOT NULL,
    title VARCHAR(200) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    accused_organization VARCHAR(200) NULL,
    estimated_amount_bdt DECIMAL(18,2) NULL,
    crime_type VARCHAR(120) NULL,
    police_case_number VARCHAR(120) NULL,
    claim_text TEXT NULL,
    spread_platform VARCHAR(120) NULL,
    affected_authority VARCHAR(200) NULL,
    affected_people_count INT NULL,
    submitted_by_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_issues_submitted_by FOREIGN KEY (submitted_by_id) REFERENCES app_users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE timeline_entries (
    id BIGINT NOT NULL AUTO_INCREMENT,
    created_at DATETIME(6) NOT NULL,
    details TEXT NOT NULL,
    entry_date DATETIME(6) NOT NULL,
    source_link VARCHAR(2048) NULL,
    system_generated BIT(1) NOT NULL,
    title VARCHAR(200) NOT NULL,
    added_by_id BIGINT NULL,
    issue_id BIGINT NOT NULL,
    system_key VARCHAR(80) NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_timeline_issue FOREIGN KEY (issue_id) REFERENCES issues (id),
    CONSTRAINT fk_timeline_added_by FOREIGN KEY (added_by_id) REFERENCES app_users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
