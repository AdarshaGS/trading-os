package com.tradingos.marketdata.aggregation;

import com.tradingos.common.domain.Candle;
import com.tradingos.common.domain.Instrument;
import com.tradingos.common.domain.Tick;
import com.tradingos.common.enums.CandleInterval;
import com.tradingos.common.value.Price;
import com.tradingos.common.value.Quantity;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;

/** Aggregates a batch of ticks belonging to one interval bucket into a single OHLCV candle. */
public final class CandleAggregator {

    public Candle aggregate(Instrument instrument, CandleInterval interval, Instant openTime, List<Tick> ticks) {
        if (ticks.isEmpty()) {
            throw new IllegalArgumentException("cannot aggregate an empty tick list");
        }
        Price open = ticks.get(0).lastTradedPrice();
        Price close = ticks.get(ticks.size() - 1).lastTradedPrice();
        Price high = ticks.stream().map(Tick::lastTradedPrice).max(Comparator.naturalOrder()).orElseThrow();
        Price low = ticks.stream().map(Tick::lastTradedPrice).min(Comparator.naturalOrder()).orElseThrow();
        Quantity volume = ticks.stream()
                .map(Tick::lastTradedQuantity)
                .reduce(Quantity.ZERO, Quantity::plus);

        return new Candle(instrument, interval, openTime, open, high, low, close, volume);
    }
}
