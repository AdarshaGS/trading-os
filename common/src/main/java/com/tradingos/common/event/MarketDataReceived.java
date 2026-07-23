package com.tradingos.common.event;

import com.tradingos.common.domain.Candle;
import java.time.Instant;
import java.util.Objects;

public record MarketDataReceived(Candle candle, Instant occurredAt) implements DomainEvent {

    public MarketDataReceived {
        Objects.requireNonNull(candle, "candle must not be null");
        Objects.requireNonNull(occurredAt, "occurredAt must not be null");
    }
}
