package com.tradingos.common.domain;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.tradingos.common.enums.CandleInterval;
import com.tradingos.common.value.Price;
import com.tradingos.common.value.Quantity;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class CandleTest {

    @Test
    void rejectsHighLowerThanLow() {
        Instrument instrument = Instrument.nseEquity("TCS");

        assertThatThrownBy(() -> new Candle(
                        instrument,
                        CandleInterval.ONE_DAY,
                        Instant.parse("2026-07-21T03:45:00Z"),
                        Price.of(100.0),
                        Price.of(99.0),
                        Price.of(101.0),
                        Price.of(100.0),
                        Quantity.of(1000)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("high");
    }
}
