package com.tradingos.common.event;

import com.tradingos.common.domain.Order;
import com.tradingos.common.domain.Trade;
import java.time.Instant;
import java.util.Objects;

public record OrderFilled(Order order, Trade trade, Instant occurredAt) implements DomainEvent {

    public OrderFilled {
        Objects.requireNonNull(order, "order must not be null");
        Objects.requireNonNull(trade, "trade must not be null");
        Objects.requireNonNull(occurredAt, "occurredAt must not be null");
    }
}
