package com.tradingos.common.event;

import com.tradingos.common.domain.Instrument;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/** Raised by the risk engine (Phase 2) or the reconciliation job when a rule is breached. {@code instrument} is empty for account-level violations (e.g. daily loss limit) not tied to one symbol. */
public record RiskViolation(String rule, Instrument instrument, String description, Instant occurredAt) implements DomainEvent {

    public RiskViolation {
        Objects.requireNonNull(rule, "rule must not be null");
        Objects.requireNonNull(description, "description must not be null");
        Objects.requireNonNull(occurredAt, "occurredAt must not be null");
    }

    public Optional<Instrument> instrumentIfAny() {
        return Optional.ofNullable(instrument);
    }
}
