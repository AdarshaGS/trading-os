package com.tradingos.common.event;

import com.tradingos.common.domain.Trade;
import java.time.Instant;
import java.util.Objects;

/** Published once a trade has been recorded, for the journal/analytics modules to consume. */
public record TradeCompleted(Trade trade, Instant occurredAt) implements DomainEvent {

    public TradeCompleted {
        Objects.requireNonNull(trade, "trade must not be null");
        Objects.requireNonNull(occurredAt, "occurredAt must not be null");
    }
}
