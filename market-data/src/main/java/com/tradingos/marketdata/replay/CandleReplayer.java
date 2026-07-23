package com.tradingos.marketdata.replay;

import com.tradingos.common.domain.Candle;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

/**
 * Replays a historical candle series in chronological order, one at a time, as if it were
 * arriving live. The Phase 3 backtesting/walk-forward engine builds on this to drive a strategy
 * through historical data using the exact same {@code evaluate()} path as live trading.
 */
public final class CandleReplayer {

    private final List<Candle> orderedCandles;

    public CandleReplayer(List<Candle> candles) {
        this.orderedCandles = candles.stream().sorted(Comparator.comparing(Candle::openTime)).toList();
    }

    public void replay(Consumer<Candle> onCandle) {
        orderedCandles.forEach(onCandle);
    }

    public int size() {
        return orderedCandles.size();
    }
}
