package com.tradingos.common.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/** A single computed indicator reading (e.g. EMA(20), RSI(14)) for an instrument at a point in time. */
public record IndicatorValue(String name, Instrument instrument, BigDecimal value, Instant timestamp) {

    public IndicatorValue {
        Objects.requireNonNull(name, "name must not be null");
        Objects.requireNonNull(instrument, "instrument must not be null");
        Objects.requireNonNull(value, "value must not be null");
        Objects.requireNonNull(timestamp, "timestamp must not be null");
    }
}
