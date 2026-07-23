package com.tradingos.common.domain;

import com.tradingos.common.value.Money;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * A point-in-time snapshot of account state. {@code cash} already reflects realized PnL from
 * closed trades; {@code unrealizedPnl} is the mark-to-market on currently open positions only.
 */
public record Portfolio(
        Money cash,
        List<Position> openPositions,
        Money realizedPnlToday,
        Money unrealizedPnl,
        Instant asOf) {

    public Portfolio {
        Objects.requireNonNull(cash, "cash must not be null");
        Objects.requireNonNull(openPositions, "openPositions must not be null");
        Objects.requireNonNull(realizedPnlToday, "realizedPnlToday must not be null");
        Objects.requireNonNull(unrealizedPnl, "unrealizedPnl must not be null");
        Objects.requireNonNull(asOf, "asOf must not be null");
        openPositions = List.copyOf(openPositions);
    }

    public Money totalEquity() {
        return cash.plus(unrealizedPnl);
    }
}
