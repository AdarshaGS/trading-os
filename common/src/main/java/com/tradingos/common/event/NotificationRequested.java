package com.tradingos.common.event;

import java.time.Instant;
import java.util.Objects;

/** Requests that the (Phase 4) notification module deliver a message. */
public record NotificationRequested(String title, String message, Instant occurredAt) implements DomainEvent {

    public NotificationRequested {
        Objects.requireNonNull(title, "title must not be null");
        Objects.requireNonNull(message, "message must not be null");
        Objects.requireNonNull(occurredAt, "occurredAt must not be null");
    }
}
