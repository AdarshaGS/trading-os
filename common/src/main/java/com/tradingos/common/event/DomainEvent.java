package com.tradingos.common.event;

import java.time.Instant;

/** Marker for every domain event published across the platform. */
public interface DomainEvent {
    Instant occurredAt();
}
