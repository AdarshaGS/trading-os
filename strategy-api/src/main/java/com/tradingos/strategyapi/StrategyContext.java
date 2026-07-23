package com.tradingos.strategyapi;

import com.tradingos.common.domain.Candle;
import com.tradingos.common.domain.IndicatorValue;
import com.tradingos.common.domain.Instrument;
import com.tradingos.common.domain.Order;
import com.tradingos.common.domain.Position;
import com.tradingos.common.enums.MarketState;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Everything a {@link TradingStrategy} is allowed to see. Strategies receive only this object —
 * they never reach into market-data, broker-integrations, or any other module directly, which is
 * what lets the strategy engine swap strategies in and out without them knowing anything about
 * the rest of the system.
 */
public record StrategyContext(
        Instrument instrument,
        Candle latestCandle,
        List<Candle> historicalCandles,
        List<IndicatorValue> indicators,
        List<Position> currentPositions,
        List<Order> openOrders,
        AccountSnapshot account,
        RiskSnapshot risk,
        MarketState marketState,
        Instant asOf) {

    public StrategyContext {
        Objects.requireNonNull(instrument, "instrument must not be null");
        Objects.requireNonNull(latestCandle, "latestCandle must not be null");
        Objects.requireNonNull(historicalCandles, "historicalCandles must not be null");
        Objects.requireNonNull(indicators, "indicators must not be null");
        Objects.requireNonNull(currentPositions, "currentPositions must not be null");
        Objects.requireNonNull(openOrders, "openOrders must not be null");
        Objects.requireNonNull(account, "account must not be null");
        Objects.requireNonNull(risk, "risk must not be null");
        Objects.requireNonNull(marketState, "marketState must not be null");
        Objects.requireNonNull(asOf, "asOf must not be null");
        historicalCandles = List.copyOf(historicalCandles);
        indicators = List.copyOf(indicators);
        currentPositions = List.copyOf(currentPositions);
        openOrders = List.copyOf(openOrders);
    }
}
