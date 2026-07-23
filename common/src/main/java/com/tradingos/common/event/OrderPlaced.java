package com.tradingos.common.event;

import com.tradingos.common.domain.Order;
import java.time.Instant;
import java.util.Objects;

public record OrderPlaced(Order order, Instant occurredAt) implements DomainEvent {

    public OrderPlaced {
        Objects.requireNonNull(order, "order must not be null");
        Objects.requireNonNull(occurredAt, "occurredAt must not be null");
    }
}
