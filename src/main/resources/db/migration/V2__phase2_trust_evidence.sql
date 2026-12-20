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
