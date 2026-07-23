-- Phase 1 baseline: proves the Flyway + MySQL wiring end-to-end. The real Orders/Trades/
-- Positions/Strategies/Journal/Backtests/Risk Logs/Audit Logs tables land in Phase 2 alongside
-- the portfolio-service and journal-service modules that own them.
CREATE TABLE app_metadata (
    metadata_key   VARCHAR(100) NOT NULL,
    metadata_value VARCHAR(255) NOT NULL,
    updated_at     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (metadata_key)
);

INSERT INTO app_metadata (metadata_key, metadata_value) VALUES ('schema_phase', '1');
