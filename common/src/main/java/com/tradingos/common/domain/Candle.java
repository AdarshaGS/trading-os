package com.tradingos.common.domain;

import com.tradingos.common.enums.CandleInterval;
import com.tradingos.common.value.Price;
import com.tradingos.common.value.Quantity;
import java.time.Instant;
import java.util.Objects;

/** An OHLCV bar for one instrument over one interval. */
public record Candle(
        Instrument instrument,
        CandleInterval interval,
        Instant openTime,
        Price open,
        Price high,
        Price low,
        Price close,
        Quantity volume) {

    public Candle {
        Objects.requireNonNull(instrument, "instrument must not be null");
        Objects.requireNonNull(interval, "interval must not be null");
        Objects.requireNonNull(openTime, "openTime must not be null");
        Objects.requireNonNull(open, "open must not be null");
        Objects.requireNonNull(high, "high must not be null");
        Objects.requireNonNull(low, "low must not be null");
        Objects.requireNonNull(close, "close must not be null");
        Objects.requireNonNull(volume, "volume must not be null");
        if (high.compareTo(low) < 0) {
            throw new IllegalArgumentException("high (%s) must not be less than low (%s)".formatted(high, low));
        }
    }
}
