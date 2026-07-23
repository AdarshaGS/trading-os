package com.tradingos.strategyapi;

import com.tradingos.common.value.Money;
import java.util.Objects;

/**
 * Lightweight risk figures made available to strategies. Until the risk-engine module exists
 * (Phase 2), this is populated directly from the active broker's positions rather than a
 * dedicated risk service — the field stays the same once that module lands.
 */
public record RiskSnapshot(Money realizedPnlToday, Money unrealizedPnl, int openPositionCount) {

    public RiskSnapshot {
        Objects.requireNonNull(realizedPnlToday, "realizedPnlToday must not be null");
        Objects.requireNonNull(unrealizedPnl, "unrealizedPnl must not be null");
        if (openPositionCount < 0) {
            throw new IllegalArgumentException("openPositionCount must not be negative");
        }
    }
}
