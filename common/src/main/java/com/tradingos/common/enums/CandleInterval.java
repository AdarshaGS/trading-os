package com.tradingos.common.enums;

import java.time.Duration;

/** Candle/bar interval. Swing and delivery strategies primarily use DAY and HOUR candles. */
public enum CandleInterval {
    FIVE_MINUTE(Duration.ofMinutes(5)),
    FIFTEEN_MINUTE(Duration.ofMinutes(15)),
    ONE_HOUR(Duration.ofHours(1)),
    ONE_DAY(Duration.ofDays(1));

    private final Duration duration;

    CandleInterval(Duration duration) {
        this.duration = duration;
    }

    public Duration duration() {
        return duration;
    }
}
