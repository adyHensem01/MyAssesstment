-- ============================================================================
-- Maybank Case Study - Transaction Management
-- PostgreSQL schema
--
-- Run this once against a fresh database, e.g.:
--   createdb maybank_assessment
--   psql -d maybank_assessment -f schema.sql
--
-- NOTE: If you'd rather skip running this by hand, the Spring Boot app can
-- also auto-create this table on startup (see backend/README section on
-- `spring.jpa.hibernate.ddl-auto`). This script is here for two reasons:
--   1) it's a deliverable the panel can read without running the app, and
--   2) it documents the indexes explicitly, which Hibernate auto-ddl won't.
-- ============================================================================

DROP TABLE IF EXISTS transactions;

CREATE TABLE transactions (
    id              BIGSERIAL PRIMARY KEY,
    account_number  VARCHAR(20)     NOT NULL,
    trx_amount      DECIMAL(18,2)   NOT NULL,
    description     VARCHAR(100)    NOT NULL,
    trx_date        DATE            NOT NULL,
    trx_time        TIME            NOT NULL,
    customer_id     VARCHAR(20)     NOT NULL,
    version         BIGINT          NOT NULL DEFAULT 0,   -- optimistic locking (JPA @Version)
    created_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP
);

CREATE INDEX idx_trx_customer    ON transactions (customer_id);
CREATE INDEX idx_trx_account     ON transactions (account_number);
CREATE INDEX idx_trx_description ON transactions (description);
CREATE INDEX idx_trx_date        ON transactions (trx_date);

COMMENT ON COLUMN transactions.version IS
  'Incremented by Hibernate on every UPDATE. Used to detect concurrent edits (optimistic locking) -> maps to HTTP 409 on conflict.';
