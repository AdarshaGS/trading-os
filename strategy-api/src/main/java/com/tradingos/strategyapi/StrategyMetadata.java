package com.tradingos.strategyapi;

import java.util.Objects;

/** Identity of a strategy plugin, returned by {@link TradingStrategy#getMetadata()}. */
public record StrategyMetadata(String id, String name, String version, String description) {

    public StrategyMetadata {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(name, "name must not be null");
        Objects.requireNonNull(version, "version must not be null");
        Objects.requireNonNull(description, "description must not be null");
        if (id.isBlank()) {
            throw new IllegalArgumentException("id must not be blank");
        }
    }
}
