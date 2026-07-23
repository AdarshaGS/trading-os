package com.tradingos.marketdata.validation;

import com.tradingos.common.domain.Candle;
import java.util.List;

/**
 * Cross-candle validation beyond what a single {@code Candle} enforces on its own (OHLC
 * consistency is validated in the Candle record itself). This checks a series is well-formed
 * before it's handed to a strategy or cached.
 */
public final class CandleValidator {

    public void validateChronological(List<Candle> candles) {
        for (int i = 1; i < candles.size(); i++) {
            Candle previous = candles.get(i - 1);
            Candle current = candles.get(i);
            if (!current.openTime().isAfter(previous.openTime())) {
                throw new IllegalArgumentException(
                        "Candle series is not strictly chronological/deduplicated at index %d: %s then %s"
                                .formatted(i, previous.openTime(), current.openTime()));
            }
            if (!current.instrument().equals(previous.instrument())) {
                throw new IllegalArgumentException(
                        "Candle series mixes instruments: %s and %s".formatted(previous.instrument(), current.instrument()));
            }
            if (current.interval() != previous.interval()) {
                throw new IllegalArgumentException(
                        "Candle series mixes intervals: %s and %s".formatted(previous.interval(), current.interval()));
            }
        }
    }
}
