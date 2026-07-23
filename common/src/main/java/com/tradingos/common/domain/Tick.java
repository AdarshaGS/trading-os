package com.tradingos.common.domain;

import com.tradingos.common.value.Price;
import com.tradingos.common.value.Quantity;
import java.time.Instant;
import java.util.Objects;

/** A single last-traded-price update for an instrument. */
public record Tick(Instrument instrument, Instant timestamp, Price lastTradedPrice, Quantity lastTradedQuantity) {

    public Tick {
        Objects.requireNonNull(instrument, "instrument must not be null");
        Objects.requireNonNull(timestamp, "timestamp must not be null");
        Objects.requireNonNull(lastTradedPrice, "lastTradedPrice must not be null");
        Objects.requireNonNull(lastTradedQuantity, "lastTradedQuantity must not be null");
    }
}
