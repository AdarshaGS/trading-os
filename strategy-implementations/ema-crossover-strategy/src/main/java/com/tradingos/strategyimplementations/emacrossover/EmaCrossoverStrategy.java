package com.tradingos.strategyimplementations.emacrossover;

import com.tradingos.common.domain.Candle;
import com.tradingos.common.domain.StrategySignal;
import com.tradingos.common.value.Price;
import com.tradingos.strategyapi.StrategyContext;
import com.tradingos.strategyapi.StrategyMetadata;
import com.tradingos.strategyapi.TradingStrategy;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Classic EMA crossover for swing/delivery trading: enters long when the fast EMA crosses above
 * the slow EMA, exits when it crosses back below. Only ever returns a decision — it never places
 * an order, sizes a position, or manages risk; that's the execution/risk engine's job (Phase 2).
 *
 * <p>The EMA here is seeded with the first close rather than an SMA of the first {@code period}
 * closes — a simplification that biases the earliest values but is negligible by the time the
 * series reaches the tail we actually check for a crossover, given the lookback is several times
 * the EMA period.
 */
@Component
public class EmaCrossoverStrategy implements TradingStrategy {

    private static final Logger LOG = LoggerFactory.getLogger(EmaCrossoverStrategy.class);
    private static final StrategyMetadata METADATA = new StrategyMetadata(
            "ema-crossover",
            "EMA Crossover",
            "0.1.0",
            "Enters long on a fast/slow EMA bullish crossover, exits on a bearish crossover. Swing/delivery only.");

    private final EmaCrossoverProperties properties;

    public EmaCrossoverStrategy(EmaCrossoverProperties properties) {
        this.properties = properties;
    }

    @Override
    public void initialize() {
        LOG.info("EMA crossover strategy initialized: fast={} slow={}", properties.shortPeriod(), properties.longPeriod());
    }

    @Override
    public StrategySignal evaluate(StrategyContext context) {
        List<BigDecimal> closes = closesIncludingLatest(context);
        int minRequired = properties.longPeriod() + 2;
        if (closes.size() < minRequired) {
            return StrategySignal.hold(
                    METADATA.id(),
                    context.instrument(),
                    "need %d candles of history, have %d".formatted(minRequired, closes.size()),
                    context.asOf());
        }

        List<BigDecimal> fastEma = ema(closes, properties.shortPeriod());
        List<BigDecimal> slowEma = ema(closes, properties.longPeriod());
        int last = closes.size() - 1;

        boolean bullishCross = fastEma.get(last - 1).compareTo(slowEma.get(last - 1)) <= 0
                && fastEma.get(last).compareTo(slowEma.get(last)) > 0;
        boolean bearishCross = fastEma.get(last - 1).compareTo(slowEma.get(last - 1)) >= 0
                && fastEma.get(last).compareTo(slowEma.get(last)) < 0;
        boolean holding = !context.currentPositions().isEmpty();

        if (bullishCross && !holding) {
            Price latestClose = context.latestCandle().close();
            Price stopLoss = new Price(latestClose.value().multiply(BigDecimal.valueOf(1 - properties.stopLossPercent() / 100)));
            Price target = new Price(latestClose.value().multiply(BigDecimal.valueOf(1 + properties.targetPercent() / 100)));
            return StrategySignal.enterLong(
                    METADATA.id(),
                    context.instrument(),
                    stopLoss,
                    target,
                    "fast EMA(%d) crossed above slow EMA(%d)".formatted(properties.shortPeriod(), properties.longPeriod()),
                    context.asOf());
        }
        if (bearishCross && holding) {
            return StrategySignal.exitLong(
                    METADATA.id(),
                    context.instrument(),
                    "fast EMA(%d) crossed below slow EMA(%d)".formatted(properties.shortPeriod(), properties.longPeriod()),
                    context.asOf());
        }
        return StrategySignal.hold(METADATA.id(), context.instrument(), "no crossover", context.asOf());
    }

    @Override
    public void shutdown() {
        LOG.info("EMA crossover strategy shut down");
    }

    @Override
    public StrategyMetadata getMetadata() {
        return METADATA;
    }

    private static List<BigDecimal> closesIncludingLatest(StrategyContext context) {
        List<Candle> historical = context.historicalCandles();
        Candle latest = context.latestCandle();
        List<BigDecimal> closes = new ArrayList<>(historical.size() + 1);
        for (Candle candle : historical) {
            closes.add(candle.close().value());
        }
        boolean latestAlreadyIncluded = !historical.isEmpty()
                && historical.get(historical.size() - 1).openTime().equals(latest.openTime());
        if (!latestAlreadyIncluded) {
            closes.add(latest.close().value());
        }
        return closes;
    }

    private static List<BigDecimal> ema(List<BigDecimal> closes, int period) {
        BigDecimal multiplier = BigDecimal.valueOf(2.0 / (period + 1));
        List<BigDecimal> result = new ArrayList<>(closes.size());
        BigDecimal previous = closes.get(0);
        result.add(previous);
        for (int i = 1; i < closes.size(); i++) {
            BigDecimal current = closes.get(i).subtract(previous).multiply(multiplier).add(previous);
            result.add(current);
            previous = current;
        }
        return result;
    }
}
