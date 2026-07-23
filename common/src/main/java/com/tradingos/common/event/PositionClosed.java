package com.tradingos.common.event;

import com.tradingos.common.domain.Position;
import com.tradingos.common.value.Money;
import java.time.Instant;
import java.util.Objects;

public record PositionClosed(Position position, Money realizedPnl, Instant occurredAt) implements DomainEvent {

    public PositionClosed {
        Objects.requireNonNull(position, "position must not be null");
        Objects.requireNonNull(realizedPnl, "realizedPnl must not be null");
        Objects.requireNonNull(occurredAt, "occurredAt must not be null");
    }
}
