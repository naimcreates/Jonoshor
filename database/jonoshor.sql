-- Jonoshor database schema (Phase 1 + Phase 2)
-- Import in MySQL / phpMyAdmin after creating the database:
--   CREATE DATABASE jonoshor CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- Demo data is inserted by the app seeder on first run, so this file is schema only.
-- Same schema as the Flyway migrations in src/main/resources/db/migration/ (V1 + V2).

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

-- Phase 2 schema: claims, verification, evidence, sources, corrections,
-- reports, plus the moderation "hidden" flag on issues.

ALTER TABLE issues ADD COLUMN hidden BIT(1) NOT NULL DEFAULT 0;

CREATE TABLE claims (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL,
    statement TEXT NOT NULL,
    source_link VARCHAR(2048) NULL,
    issue_id BIGINT NULL,
    submitted_by_id BIGINT NOT NULL,
    status ENUM('FALSE','MISLEADING','UNDER_REVIEW','UNVERIFIED','VERIFIED') NOT NULL,
    hidden BIT(1) NOT NULL DEFAULT 0,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_claims_issue FOREIGN KEY (issue_id) REFERENCES issues (id),
    CONSTRAINT fk_claims_submitted_by FOREIGN KEY (submitted_by_id) REFERENCES app_users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE verification_records (
    id BIGINT NOT NULL AUTO_INCREMENT,
    claim_id BIGINT NOT NULL,
    verifier_id BIGINT NOT NULL,
    verdict ENUM('FALSE','MISLEADING','UNDER_REVIEW','UNVERIFIED','VERIFIED') NOT NULL,
    level ENUM('COMMUNITY','EXPERT','OFFICIAL') NOT NULL,
    rationale TEXT NOT NULL,
    source_links TEXT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_verification_claim FOREIGN KEY (claim_id) REFERENCES claims (id),
    CONSTRAINT fk_verification_verifier FOREIGN KEY (verifier_id) REFERENCES app_users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE evidence (
    id BIGINT NOT NULL AUTO_INCREMENT,
    file_name VARCHAR(255) NOT NULL,
    stored_name VARCHAR(255) NOT NULL,
    content_type VARCHAR(120) NULL,
    size_bytes BIGINT NOT NULL,
    description VARCHAR(1000) NULL,
    claim_id BIGINT NULL,
    issue_id BIGINT NULL,
    uploaded_by_id BIGINT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_evidence_stored_name (stored_name),
    CONSTRAINT fk_evidence_claim FOREIGN KEY (claim_id) REFERENCES claims (id),
    CONSTRAINT fk_evidence_issue FOREIGN KEY (issue_id) REFERENCES issues (id),
    CONSTRAINT fk_evidence_uploaded_by FOREIGN KEY (uploaded_by_id) REFERENCES app_users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE sources (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(200) NOT NULL,
    url VARCHAR(2048) NOT NULL,
    type ENUM('GOVERNMENT','NEWS','OTHER','SOCIAL') NOT NULL,
    reliability_score INT NOT NULL,
    created_by_id BIGINT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_sources_url (url(512)),
    CONSTRAINT fk_sources_created_by FOREIGN KEY (created_by_id) REFERENCES app_users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE correction_entries (
    id BIGINT NOT NULL AUTO_INCREMENT,
    claim_id BIGINT NOT NULL,
    actor_id BIGINT NOT NULL,
    action VARCHAR(60) NOT NULL,
    old_value TEXT NULL,
    new_value TEXT NULL,
    note VARCHAR(1000) NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_correction_claim FOREIGN KEY (claim_id) REFERENCES claims (id),
    CONSTRAINT fk_correction_actor FOREIGN KEY (actor_id) REFERENCES app_users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE reports (
    id BIGINT NOT NULL AUTO_INCREMENT,
    target_type ENUM('CLAIM','ISSUE') NOT NULL,
    target_id BIGINT NOT NULL,
    reporter_id BIGINT NOT NULL,
    reason VARCHAR(1000) NOT NULL,
    status ENUM('DISMISSED','OPEN','RESOLVED') NOT NULL,
    resolved_by_id BIGINT NULL,
    resolution_note VARCHAR(1000) NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_reports_reporter FOREIGN KEY (reporter_id) REFERENCES app_users (id),
    CONSTRAINT fk_reports_resolved_by FOREIGN KEY (resolved_by_id) REFERENCES app_users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
