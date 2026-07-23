package com.tradingos.common.event;

import com.tradingos.common.domain.StrategySignal;
import java.time.Instant;
import java.util.Objects;

public record SignalGenerated(StrategySignal signal, Instant occurredAt) implements DomainEvent {

    public SignalGenerated {
        Objects.requireNonNull(signal, "signal must not be null");
        Objects.requireNonNull(occurredAt, "occurredAt must not be null");
    }
}
