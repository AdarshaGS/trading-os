package com.tradingos.strategyapi;

import com.tradingos.common.value.Money;
import java.time.Instant;
import java.util.Objects;

/** Account balance as of the moment a {@link StrategyContext} was built. Sourced from the active broker. */
public record AccountSnapshot(Money cash, Money totalEquity, Instant asOf) {

    public AccountSnapshot {
        Objects.requireNonNull(cash, "cash must not be null");
        Objects.requireNonNull(totalEquity, "totalEquity must not be null");
        Objects.requireNonNull(asOf, "asOf must not be null");
    }
}
